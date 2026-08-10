package com.sitefilm.etl.infrastructure.provider.tmdb.mapper;

import com.sitefilm.etl.domain.model.locale.DBIso;
import com.sitefilm.etl.domain.model.person.DataPersonTranslation;
import com.sitefilm.etl.domain.service.LocaleRegistry;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.PersonData;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.person.PersonTranslationDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PersonTranslationMapperTest {

    private PersonTranslationMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new PersonTranslationMapper(new LocaleRegistry());
    }

    @Test
    void aggregatesTranslationsAndAddsMissing() {
        List<PersonTranslationDto> translations = List.of(
                dto("ru", "RU", "Имя", "Биография"),
                dto("fr", "FR", "Nom", "Biographie")
        );

        List<DataPersonTranslation> result = mapper.mapTranslation(
                translations, "Original Name", "Original Biography");

        assertThat(result).hasSize(6);
        var en = findByLocale(result, DBIso.ISO_EN.getCode());
        assertThat(en.getLocaleName()).isEqualTo("Original Name");
        assertThat(en.getBiography()).isEqualTo("Original Biography");
    }

    @Test
    void nullRequestFields_returnsNullPlaceholders() {
        List<DataPersonTranslation> result = mapper.mapTranslation(
                Collections.emptyList(), null, null);

        var en = findByLocale(result, DBIso.ISO_EN.getCode());
        assertThat(en.getLocaleName()).isNull();
        assertThat(en.getBiography()).isNull();
    }

    @Test
    void filtersOutLocalesNotInAllowedSets() {
        List<PersonTranslationDto> translations = List.of(
                dto("it", "IT", "Nome", "Biografia"),
                dto("ru", "RU", "Имя", "Биография")
        );

        List<DataPersonTranslation> result = mapper.mapTranslation(translations, "Name", "Bio");

        assertThat(result.stream().filter(t -> "it-IT".equals(t.getLocale()))).isEmpty();
        assertThat(findByLocale(result, "ru-RU").getLocaleName()).isEqualTo("Имя");
    }

    private static PersonTranslationDto dto(String iso639, String iso3166,
                                            String name, String biography) {
        PersonData data = new PersonData();
        data.setName(name);
        data.setBiography(biography);
        PersonTranslationDto dto = new PersonTranslationDto();
        dto.setIso_3166_1(iso3166);
        dto.setIso_639_1(iso639);
        dto.setPersonData(data);
        return dto;
    }

    private static DataPersonTranslation findByLocale(List<DataPersonTranslation> list, String locale) {
        return list.stream()
                .filter(t -> locale.equals(t.getLocale()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Locale " + locale + " not found"));
    }
}
