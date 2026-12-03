package com.sitefilm.etl.application.strategies;

import com.sitefilm.etl.application.collector.MissingTranslationProcessor;
import com.sitefilm.etl.application.model.enums.LoadContentType;
import com.sitefilm.etl.application.strategies.context.ContentLoadContext;
import com.sitefilm.etl.application.strategies.tmdb.PersistPerson;
import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.person.DataPersonTranslation;
import com.sitefilm.etl.domain.model.person.Person;
import com.sitefilm.etl.domain.model.person.PersonIds;
import com.sitefilm.etl.domain.model.person.PersonRef;
import com.sitefilm.etl.infrastructure.persistense.tmdb.service.PersonPersistenceService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PersistPersonTest {

    private static final Person NEW_PERSON = Person.builder().name("John").externalId(101L)
            .source(Source.TMDB).personTranslation(List.of(new DataPersonTranslation("ru-RU", "Джон", null)))
            .build();
    private static final PersonIds EXISTING = new PersonIds(50L, 201L);

    @Mock
    private PersonPersistenceService personPersistenceService;

    @Mock
    private MissingTranslationProcessor missingTranslationProcessor;

    @InjectMocks
    private PersistPerson persistPerson;

    @Test
    void savesNewPersonsAndMergesWithExisting() {
        ContentLoadContext context = start(List.of(NEW_PERSON), List.of(EXISTING));

        Person saved = build(99L, "John", 101L, List.of(new DataPersonTranslation("ru-RU", "Джон", null)));
        when(personPersistenceService.save(any())).thenReturn(Set.of(saved));

        ContentLoadContext result = persistPerson.execute(context);

        verify(personPersistenceService).save(List.of(NEW_PERSON));
        verify(missingTranslationProcessor).saveMissingPersonTranslations(any());

        assertThat(result.savedPersons()).hasSize(2);
        PersonRef persisted = find(result.savedPersons(), 99L);
        assertThat(persisted.externalId()).isEqualTo(101L);
        PersonRef stub = find(result.savedPersons(), 50L);
        assertThat(stub.externalId()).isEqualTo(201L);
    }

    @Test
    void noExistingPersons_onlyNewReturned() {
        ContentLoadContext context = start(List.of(NEW_PERSON), List.of());
        when(personPersistenceService.save(any())).thenReturn(Set.of(build(100L, "Jane", 102L, null)));

        ContentLoadContext result = persistPerson.execute(context);

        assertThat(result.savedPersons()).hasSize(1);
        assertThat(result.savedPersons().iterator().next().id()).isEqualTo(100L);
    }

    @Test
    void noNewPersons_onlyExistingReturned() {
        ContentLoadContext context = start(List.of(), List.of(EXISTING));
        when(personPersistenceService.save(any())).thenReturn(Set.of());

        ContentLoadContext result = persistPerson.execute(context);

        assertThat(result.savedPersons()).hasSize(1);
        PersonRef stub = result.savedPersons().iterator().next();
        assertThat(stub.id()).isEqualTo(50L);
        assertThat(stub.externalId()).isEqualTo(201L);
    }

    private static ContentLoadContext start(List<Person> newPersons, List<PersonIds> existingPersonIds) {
        return ContentLoadContext.start(1L, LoadContentType.TMDB_SERIES)
                .withFetchedPersons(null, newPersons, existingPersonIds, null);
    }

    private static Person build(Long id, String name, Long externalId,
                                 List<DataPersonTranslation> translations) {
        return Person.builder().id(id).name(name).externalId(externalId)
                .source(Source.TMDB).personTranslation(translations).build();
    }

    private static PersonRef find(Set<PersonRef> persons, Long id) {
        return persons.stream().filter(p -> id.equals(p.id())).findFirst().orElseThrow();
    }
}
