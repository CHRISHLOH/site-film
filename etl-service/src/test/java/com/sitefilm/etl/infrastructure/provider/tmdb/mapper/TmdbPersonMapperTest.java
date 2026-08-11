package com.sitefilm.etl.infrastructure.provider.tmdb.mapper;

import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.person.CareerType;
import com.sitefilm.etl.domain.model.person.Gender;
import com.sitefilm.etl.domain.service.LocaleRegistry;
import com.sitefilm.etl.infrastructure.provider.tmdb.adapter.imported.RawPersonData;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.person.PersonDetailsResponseDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TmdbPersonMapperTest {

    private TmdbPersonMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new TmdbPersonMapper(new PersonTranslationMapper(new LocaleRegistry()));
    }

    @Test
    void castMapping_mapsAllFields() {
        PersonDetailsResponseDto dto = new PersonDetailsResponseDto();
        dto.setExternalId(101L);
        dto.setName("John Doe");
        dto.setBirthDate(LocalDate.of(1980, 1, 1));
        dto.setDeathDate(null);
        dto.setGender((short) 2);
        dto.setPlaceOfBirth("New York");
        dto.setKnownAs("Acting");
        dto.setBiography("Actor biography");

        List<RawPersonData> result = mapper.castMapping(List.of(dto));

        assertThat(result).hasSize(1);
        RawPersonData r = result.getFirst();
        assertThat(r.getExternalId()).isEqualTo(101L);
        assertThat(r.getName()).isEqualTo("John Doe");
        assertThat(r.getBirthDate()).isEqualTo(LocalDate.of(1980, 1, 1));
        assertThat(r.getDeathDate()).isNull();
        assertThat(r.getGender()).isEqualTo(Gender.MALE);
        assertThat(r.getBirthPlace()).isEqualTo("New York");
        assertThat(r.getSource()).isEqualTo(Source.TMDB);
    }

    @Test
    void castMapping_nullGender_defaultsToUnknown() {
        PersonDetailsResponseDto dto = personWithGender(null);
        RawPersonData r = mapper.castMapping(List.of(dto)).getFirst();
        assertThat(r.getGender()).isEqualTo(Gender.UNKNOWN);
    }

    @Test
    void castMapping_negativeGender_defaultsToUnknown() {
        PersonDetailsResponseDto dto = personWithGender((short) -1);
        RawPersonData r = mapper.castMapping(List.of(dto)).getFirst();
        assertThat(r.getGender()).isEqualTo(Gender.UNKNOWN);
    }

    @Test
    void castMapping_genderOutOfRange_defaultsToUnknown() {
        PersonDetailsResponseDto dto = personWithGender((short) 3);
        RawPersonData r = mapper.castMapping(List.of(dto)).getFirst();
        assertThat(r.getGender()).isEqualTo(Gender.UNKNOWN);
    }

    @Test
    void castMapping_knownAsActing_mapsToActors() {
        PersonDetailsResponseDto dto = personWithGender((short) 1);
        dto.setKnownAs("Acting");
        RawPersonData r = mapper.castMapping(List.of(dto)).getFirst();
        assertThat(r.getKnownAs().getValue()).isEqualTo("Actors");
    }

    @Test
    void castMapping_knownAsUnknown_mapsToUnknown() {
        PersonDetailsResponseDto dto = personWithGender((short) 1);
        dto.setKnownAs("Nonexistent");
        RawPersonData r = mapper.castMapping(List.of(dto)).getFirst();
        assertThat(r.getKnownAs()).isEqualTo(CareerType.UNKNOWN);
    }

    private static PersonDetailsResponseDto personWithGender(Short gender) {
        PersonDetailsResponseDto dto = new PersonDetailsResponseDto();
        dto.setExternalId(1L);
        dto.setName("Name");
        dto.setGender(gender);
        dto.setKnownAs("Acting");
        return dto;
    }
}
