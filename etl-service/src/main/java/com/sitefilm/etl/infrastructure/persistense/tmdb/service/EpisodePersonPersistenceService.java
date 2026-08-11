package com.sitefilm.etl.infrastructure.persistense.tmdb.service;

import com.sitefilm.etl.domain.model.ref.EpisodePerson;
import com.sitefilm.etl.domain.port.repository.EpisodePersonRepositoryPort;
import com.sitefilm.etl.infrastructure.persistense.tmdb.service.fallback.EpisodePersonFallbackService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class EpisodePersonPersistenceService {
    private final EpisodePersonRepositoryPort repository;
    private final EpisodePersonFallbackService fallbackService;
    private final BatchFallbackHelper batchFallbackHelper;

    public EpisodePersonPersistenceService(EpisodePersonRepositoryPort repository,
                                           EpisodePersonFallbackService fallbackService,
                                           BatchFallbackHelper batchFallbackHelper) {
        this.repository = repository;
        this.fallbackService = fallbackService;
        this.batchFallbackHelper = batchFallbackHelper;
    }

    @Transactional
    public void save(List<EpisodePerson> persons) {
        if (persons == null || persons.isEmpty()) return;
        batchFallbackHelper.saveBatchWithFallback(
                persons,
                repository::saveEpisodePersons,
                fallbackService::saveOneEpisodePersonSafely
        );
    }
}