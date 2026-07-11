package com.sitefilm.etl.infrastructure.persistense.tmdb.service;

import com.sitefilm.etl.domain.model.person.Person;
import com.sitefilm.etl.domain.port.repository.PersonRepositoryPort;
import com.sitefilm.etl.domain.model.person.PersonIds;
import com.sitefilm.etl.domain.model.person.PersonTranslationRow;
import com.sitefilm.etl.infrastructure.persistense.tmdb.service.fallback.PersonPersistenceFallbackService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class PersonSaveService {
    private final PersonRepositoryPort repository;
    private final PersonPersistenceFallbackService fallbackService;
    private final BatchFallbackHelper batchFallbackHelper;

    public PersonSaveService(PersonRepositoryPort repository,
                             PersonPersistenceFallbackService fallbackService,
                             BatchFallbackHelper batchFallbackHelper) {
        this.repository = repository;
        this.fallbackService = fallbackService;
        this.batchFallbackHelper = batchFallbackHelper;
    }

    @Transactional
    protected void savePersonSafely(List<Person> persons, Map<Long, Person> personMap, List<Long> externalIds) {
        batchFallbackHelper.saveBatchWithFallback(
                persons,
                repository::savePersons,
                person -> fallbackService.saveOnePersonSafely(person, personMap, externalIds)
        );
    }

    @Transactional
    protected void saveTranslationSafely(List<PersonTranslationRow> translations, List<PersonIds> personsWithId) {
        batchFallbackHelper.saveBatchWithFallback(
                translations,
                repository::saveTranslation,
                t -> fallbackService.saveOnePersonTranslationSafely(t, personsWithId)
        );
    }
}
