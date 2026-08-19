package com.sitefilm.etl.infrastructure.persistense.anilist;

import com.sitefilm.etl.domain.model.tag.Tag;
import com.sitefilm.etl.domain.model.tag.TagIds;
import com.sitefilm.etl.domain.port.repository.TagRepositoryPort;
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
public class TagPersistenceService {
    private final TagRepositoryPort repository;
    private final TagFallbackService fallbackService;
    private final BatchFallbackHelper batchFallbackHelper;

    public TagPersistenceService(TagRepositoryPort repository,
                                 TagFallbackService fallbackService,
                                 BatchFallbackHelper batchFallbackHelper) {
        this.repository = repository;
        this.fallbackService = fallbackService;
        this.batchFallbackHelper = batchFallbackHelper;
    }

    @Transactional
    public Set<Tag> save(List<Tag> tags) {
        if (tags == null || tags.isEmpty()) {
            return Collections.emptySet();
        }
        Map<Long, Tag> tagMap = tags.stream()
                .collect(Collectors.toMap(Tag::getExternalId, t -> t));
        List<Long> externalIds = tags.stream().map(Tag::getExternalId).toList();
        batchFallbackHelper.saveBatchWithFallback(
                tags,
                repository::saveTags,
                fallbackService::saveOneTagSafely
        );
        List<TagIds> saved = repository.getTagsWithIds(externalIds);
        saved.forEach(t -> {
            Tag tag = tagMap.get(t.externalId());
            if (tag != null) {
                tag.setId(t.id());
            }
        });
        return new HashSet<>(tagMap.values());
    }
}
