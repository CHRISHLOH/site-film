package com.sitefilm.etl.infrastructure.persistense.anilist;

import com.sitefilm.etl.domain.model.studio.Studio;
import com.sitefilm.etl.domain.model.studio.StudioIds;
import com.sitefilm.etl.domain.port.repository.StudioRepositoryPort;
import com.sitefilm.etl.infrastructure.persistense.tmdb.service.BatchFallbackHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class StudioPersistenceService {
    private final StudioRepositoryPort repository;
    private final StudioFallbackService fallbackService;
    private final BatchFallbackHelper batchFallbackHelper;

    public StudioPersistenceService(StudioRepositoryPort repository,
                                    StudioFallbackService fallbackService,
                                    BatchFallbackHelper batchFallbackHelper) {
        this.repository = repository;
        this.fallbackService = fallbackService;
        this.batchFallbackHelper = batchFallbackHelper;
    }

    @Transactional
    public Set<Studio> save(List<Studio> studios) {
        if (studios == null || studios.isEmpty()) {
            return Collections.emptySet();
        }
        Map<Long, Studio> studioMap = studios.stream()
                .collect(Collectors.toMap(Studio::getExternalId, s -> s));
        List<Long> externalIds = studios.stream().map(Studio::getExternalId).toList();
        batchFallbackHelper.saveBatchWithFallback(
                studios,
                repository::saveStudios,
                fallbackService::saveOneStudioSafely
        );
        List<StudioIds> saved = repository.getStudiosWithIds(externalIds);
        saved.forEach(s -> {
            Studio studio = studioMap.get(s.externalId());
            if (studio != null) {
                studio.setId(s.id());
            }
        });
        return new HashSet<>(studioMap.values());
    }
}
