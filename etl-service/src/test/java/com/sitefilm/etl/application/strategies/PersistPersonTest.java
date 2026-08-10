package com.sitefilm.etl.application.strategies;

import com.sitefilm.etl.application.collector.MissingTranslationProcessor;
import com.sitefilm.etl.application.collector.dto.PersonTransferTranslation;
import com.sitefilm.etl.application.model.enums.LoadContentType;
import com.sitefilm.etl.application.strategies.context.ContentLoadContext;
import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.person.DataPersonTranslation;
import com.sitefilm.etl.domain.model.person.Person;
import com.sitefilm.etl.domain.model.person.PersonIds;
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

    @Mock
    private PersonPersistenceService personPersistenceService;

    @Mock
    private MissingTranslationProcessor missingTranslationProcessor;

    @InjectMocks
    private PersistPerson persistPerson;

    @Test
    void savesNewPersonsAndMergesWithExisting() {
        Person newPerson = Person.builder()
                .name("John").externalId(101L).source(Source.TMDB)
                .personTranslation(List.of(new DataPersonTranslation("ru-RU", "Джон", null)))
                .build();
        PersonIds existing = new PersonIds(50L, 201L);

        ContentLoadContext context = ContentLoadContext.start(1L, LoadContentType.TMDB_SERIES)
                .withFetchedPersons(null,
                        List.of(newPerson),
                        List.of(existing),
                        null);

        Person saved = Person.builder().id(99L).name("John").externalId(101L)
                .source(Source.TMDB)
                .personTranslation(List.of(new DataPersonTranslation("ru-RU", "Джон", null)))
                .build();
        when(personPersistenceService.save(any())).thenReturn(Set.of(saved));

        ContentLoadContext result = persistPerson.execute(context);

        verify(personPersistenceService).save(List.of(newPerson));
        verify(missingTranslationProcessor).saveMissingPersonTranslations(any());

        assertThat(result.savedPersons()).hasSize(2);
        Person savedPersisted = findById(result.savedPersons(), 99L);
        assertThat(savedPersisted.getExternalId()).isEqualTo(101L);

        Person existingStub = findById(result.savedPersons(), 50L);
        assertThat(existingStub.getExternalId()).isEqualTo(201L);
        assertThat(existingStub.getName()).isNull();
    }

    @Test
    void noExistingPersons_onlyNewReturned() {
        Person newPerson = Person.builder().name("Jane").externalId(102L).source(Source.TMDB).build();
        ContentLoadContext context = ContentLoadContext.start(1L, LoadContentType.TMDB_MOVIE)
                .withFetchedPersons(null, List.of(newPerson), List.of(), null);

        Person saved = Person.builder().id(100L).name("Jane").externalId(102L)
                .source(Source.TMDB).build();
        when(personPersistenceService.save(any())).thenReturn(Set.of(saved));

        ContentLoadContext result = persistPerson.execute(context);

        assertThat(result.savedPersons()).hasSize(1);
        assertThat(result.savedPersons().iterator().next().getId()).isEqualTo(100L);
    }

    @Test
    void noNewPersons_onlyExistingReturned() {
        PersonIds existing = new PersonIds(51L, 202L);
        ContentLoadContext context = ContentLoadContext.start(1L, LoadContentType.TMDB_SERIES)
                .withFetchedPersons(null, List.of(), List.of(existing), null);
        when(personPersistenceService.save(any())).thenReturn(Set.of());

        ContentLoadContext result = persistPerson.execute(context);

        assertThat(result.savedPersons()).hasSize(1);
        Person stub = result.savedPersons().iterator().next();
        assertThat(stub.getId()).isEqualTo(51L);
        assertThat(stub.getExternalId()).isEqualTo(202L);
    }

    private static Person findById(Set<Person> persons, Long id) {
        return persons.stream().filter(p -> id.equals(p.getId())).findFirst().orElseThrow();
    }
}
