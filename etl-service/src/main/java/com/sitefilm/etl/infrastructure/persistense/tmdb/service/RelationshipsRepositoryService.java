package com.sitefilm.etl.infrastructure.persistense.tmdb.service;

import com.sitefilm.etl.domain.model.ref.*;
import com.sitefilm.etl.domain.port.repository.RelationshipsRepositoryPort;
import com.sitefilm.etl.infrastructure.persistense.tmdb.service.fallback.RelationshipFallbackService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RelationshipsRepositoryService {
    private final RelationshipsRepositoryPort repository;
    private final RelationshipFallbackService fallbackService;
    private final BatchFallbackHelper batchFallbackHelper;

    public RelationshipsRepositoryService(RelationshipsRepositoryPort repository,
                                          RelationshipFallbackService fallbackService,
                                          BatchFallbackHelper batchFallbackHelper) {
        this.repository = repository;
        this.fallbackService = fallbackService;
        this.batchFallbackHelper = batchFallbackHelper;
    }

    @Transactional
    public void save(RelationshipsAggregatedData data) {
        saveGenresSafely(data.contentGenre());
        saveCountriesSafely(data.contentCountry());
        saveLanguagesSafely(data.contentLanguage());
        saveContentPersonSafely(data.contentPerson());
    }

    private void saveGenresSafely(List<ContentGenre> contentGenres) {
        batchFallbackHelper.saveBatchWithFallback(
                contentGenres,
                repository::saveGenres,
                fallbackService::saveOneGenreSafely
        );
    }

    private void saveCountriesSafely(List<ContentCountry> contentCountries) {
        batchFallbackHelper.saveBatchWithFallback(
                contentCountries,
                repository::saveCountries,
                fallbackService::saveOneCountrySafely
        );
    }

    private void saveLanguagesSafely(List<ContentLanguage> contentLanguages) {
        batchFallbackHelper.saveBatchWithFallback(
                contentLanguages,
                repository::saveLanguages,
                fallbackService::saveOneLanguageSafely
        );
    }

    private void saveContentPersonSafely(List<ContentPerson> contentPersons) {
        batchFallbackHelper.saveBatchWithFallback(
                contentPersons,
                repository::saveContentPerson,
                fallbackService::saveOneContentPersonSafely
        );
    }
}
