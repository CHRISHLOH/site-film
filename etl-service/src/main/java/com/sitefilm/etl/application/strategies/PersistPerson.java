package com.sitefilm.etl.application.strategies;

import com.sitefilm.etl.application.collector.MissingTranslationProcessor;
import com.sitefilm.etl.application.collector.dto.PersonTransferTranslation;
import com.sitefilm.etl.application.strategies.context.ContentLoadContext;
import com.sitefilm.etl.domain.model.person.Person;
import com.sitefilm.etl.infrastructure.persistense.tmdb.service.PersonPersistenceService;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class PersistPerson implements LoadStep {
    private final PersonPersistenceService personPersistenceService;
    private final MissingTranslationProcessor  missingTranslationProcessor;

    public PersistPerson(PersonPersistenceService personPersistenceService, MissingTranslationProcessor missingTranslationProcessor) {
        this.personPersistenceService = personPersistenceService;
        this.missingTranslationProcessor = missingTranslationProcessor;
    }

    @Override
    public ContentLoadContext execute(ContentLoadContext context) {
        Set<Person> newlySaved = personPersistenceService.save(context.newPersons());

        List<PersonTransferTranslation> ptt = newlySaved.stream()
                .map(person -> new PersonTransferTranslation(person.getId(), person.getPersonTranslation()))
                .toList();
        missingTranslationProcessor.saveMissingPersonTranslations(ptt);

        // Существующие персоны представлены заглушкой: только id и externalId.
        // Поля name, gender, birthDate и др. — null. Потребители вниз по pipeline
        // (RelationshipsAggregator, PersistEpisodeRelationships) используют только
        // getId() и getExternalId() — безопасно. При рефакторинге проверять контракт.
        Set<Person> existingRefs = context.existingPersonIds().stream()
                .map(p -> Person.builder()
                        .id(p.id())
                        .externalId(p.external_id())
                        .build())
                .collect(Collectors.toSet());
        Set<Person> allPersons = new HashSet<>(newlySaved);
        allPersons.addAll(existingRefs);

        return context.withSavedPersons(allPersons);
    }
}