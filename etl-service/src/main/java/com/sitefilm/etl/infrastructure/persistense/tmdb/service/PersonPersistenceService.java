package com.sitefilm.etl.infrastructure.persistense.tmdb.service;

import com.sitefilm.etl.domain.model.person.Person;
import com.sitefilm.etl.domain.port.repository.PersonRepositoryPort;
import com.sitefilm.etl.domain.model.person.PersonIds;
import com.sitefilm.etl.domain.model.person.PersonTranslationRow;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PersonPersistenceService {
    private final PersonSaveService saveService;
    private final PersonRepositoryPort repository;

    public PersonPersistenceService(PersonSaveService saveService, PersonRepositoryPort repository) {
        this.saveService = saveService;
        this.repository = repository;
    }

    public Set<Person> save(List<Person> persons) {
        if (persons == null || persons.isEmpty()) {
            return Collections.emptySet();
        }
        Map<Long, Person> personMap = persons.stream().collect(Collectors.toMap(Person::getExternalId, person -> person));
        List<Long> externalIds = persons.stream().map(Person::getExternalId).collect(Collectors.toList());
        Set<Long> alreadySavedExternalIds = repository.getPersonsWithId(externalIds).stream()
                .map(PersonIds::external_id)
                .collect(Collectors.toSet());
        List<Person> toInsert = persons.stream()
                .filter(p -> !alreadySavedExternalIds.contains(p.getExternalId()))
                .toList();
        saveService.savePersonSafely(toInsert, personMap, externalIds);
        List<PersonIds> personsWithId = repository.getPersonsWithId(externalIds);
        personsWithId.forEach(p -> {
            Person person = personMap.get(p.external_id());
            if (person != null) {
                person.setId(p.id());
            }
        });
        List<PersonTranslationRow> allTranslations = personMap.values().stream()
                .filter(p -> p.getId() != null && p.getPersonTranslation() != null)
                .flatMap(p -> p.getPersonTranslation().stream()
                        .map(t -> new PersonTranslationRow(
                                p.getId(),
                                t.getLocale(),
                                t.getLocaleName(),
                                t.getBiography())))
                .toList();
        saveService.saveTranslationSafely(allTranslations, personsWithId);
        return new HashSet<>(personMap.values());
    }
}
