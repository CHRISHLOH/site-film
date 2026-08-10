package com.sitefilm.etl.application.mapper.tmdb;

import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.person.CareerType;
import com.sitefilm.etl.domain.model.person.Gender;
import com.sitefilm.etl.domain.model.person.Person;
import com.sitefilm.etl.domain.model.provider.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PersonMapperTest {

    private static final LocalDate BIRTH = LocalDate.of(1980, 1, 1);
    private static final LocalDate DEATH = LocalDate.of(2025, 1, 1);
    private static final ProviderPerson FULL = new ProviderPerson("John Doe", BIRTH, DEATH,
            Gender.MALE, "New York", CareerType.ACTORS, 101L, Source.TMDB, List.of());

    private final PersonMapper mapper = new PersonMapper();

    @Test
    void aggregateToDomain_mapsAllFields() {
        Person person = mapper.aggregateToDomain(List.of(FULL)).getFirst();

        assertThat(person.getName()).isEqualTo("John Doe");
        assertThat(person.getBirthDate()).isEqualTo(BIRTH);
        assertThat(person.getDeathDate()).isEqualTo(DEATH);
        assertThat(person.getGender()).isEqualTo(Gender.MALE);
        assertThat(person.getBirthPlace()).isEqualTo("New York");
        assertThat(person.getKnownAs()).isEqualTo(CareerType.ACTORS);
        assertThat(person.getExternalId()).isEqualTo(101L);
        assertThat(person.getSource()).isEqualTo(Source.TMDB);
    }

    @Test
    void aggregateToDomain_nullFieldsPreserved() {
        Person person = mapper.aggregateToDomain(List.of(
                new ProviderPerson("Name", null, null, null, null, null, 1L, Source.TMDB, List.of())
        )).getFirst();

        assertThat(person.getBirthDate()).isNull();
        assertThat(person.getDeathDate()).isNull();
        assertThat(person.getGender()).isNull();
        assertThat(person.getBirthPlace()).isNull();
        assertThat(person.getKnownAs()).isNull();
    }

    @Test
    void aggregateToDomain_emptyList() {
        assertThat(mapper.aggregateToDomain(Collections.emptyList())).isEmpty();
    }

    @Test
    void concatPersons_mergesCastAndCrew() {
        assertThat(mapper.concatPersons(credits(
                List.of(new ProviderCast(1L, "Hero", (short) 1)),
                List.of(new ProviderCrew(2L, "Directing", "Director")))))
                .containsExactly(1L, 2L);
    }

    @Test
    void concatPersons_removesDuplicates() {
        assertThat(mapper.concatPersons(credits(
                List.of(new ProviderCast(1L, "Hero", (short) 1)),
                List.of(new ProviderCrew(1L, "Directing", "Director")))))
                .containsExactly(1L);
    }

    @Test
    void concatPersons_emptyLists() {
        assertThat(mapper.concatPersons(credits(List.of(), List.of()))).isEmpty();
    }

    private static ProviderCredits credits(List<ProviderCast> cast, List<ProviderCrew> crew) {
        return new ProviderCredits(cast, crew);
    }
}
