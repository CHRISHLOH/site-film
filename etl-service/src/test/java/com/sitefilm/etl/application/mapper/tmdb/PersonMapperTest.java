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

    private final PersonMapper mapper = new PersonMapper();

    @Test
    void aggregateToDomain_mapsAllFields() {
        ProviderPerson p = new ProviderPerson("John Doe",
                LocalDate.of(1980, 1, 1),
                LocalDate.of(2025, 1, 1),
                Gender.MALE, "New York", CareerType.ACTORS,
                101L, Source.TMDB, List.of());

        List<Person> result = mapper.aggregateToDomain(List.of(p));

        assertThat(result).hasSize(1);
        Person person = result.getFirst();
        assertThat(person.getName()).isEqualTo("John Doe");
        assertThat(person.getBirthDate()).isEqualTo(LocalDate.of(1980, 1, 1));
        assertThat(person.getDeathDate()).isEqualTo(LocalDate.of(2025, 1, 1));
        assertThat(person.getGender()).isEqualTo(Gender.MALE);
        assertThat(person.getBirthPlace()).isEqualTo("New York");
        assertThat(person.getKnownAs()).isEqualTo(CareerType.ACTORS);
        assertThat(person.getExternalId()).isEqualTo(101L);
        assertThat(person.getSource()).isEqualTo(Source.TMDB);
    }

    @Test
    void aggregateToDomain_nullFieldsPreserved() {
        ProviderPerson p = new ProviderPerson("Name", null, null, null, null, null,
                1L, Source.TMDB, List.of());

        List<Person> result = mapper.aggregateToDomain(List.of(p));

        Person person = result.getFirst();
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
        ProviderCredits credits = new ProviderCredits(
                List.of(new ProviderCast(1L, "Hero", (short) 1)),
                List.of(new ProviderCrew(2L, "Directing", "Director"))
        );

        List<Long> ids = mapper.concatPersons(credits);

        assertThat(ids).containsExactly(1L, 2L);
    }

    @Test
    void concatPersons_removesDuplicates() {
        ProviderCredits credits = new ProviderCredits(
                List.of(new ProviderCast(1L, "Hero", (short) 1)),
                List.of(new ProviderCrew(1L, "Directing", "Director"))
        );

        List<Long> ids = mapper.concatPersons(credits);

        assertThat(ids).containsExactly(1L);
    }

    @Test
    void concatPersons_emptyLists() {
        ProviderCredits credits = new ProviderCredits(List.of(), List.of());

        assertThat(mapper.concatPersons(credits)).isEmpty();
    }
}
