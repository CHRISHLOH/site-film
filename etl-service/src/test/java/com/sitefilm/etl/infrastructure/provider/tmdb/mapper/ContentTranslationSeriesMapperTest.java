package com.sitefilm.etl.infrastructure.provider.tmdb.mapper;

import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import com.sitefilm.etl.domain.service.LocaleRegistry;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.SeriesDataTranslations;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.SeriesTranslationsDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ContentTranslationSeriesMapperTest {

    private ContentTranslationSeriesMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new ContentTranslationSeriesMapper(new LocaleRegistry());
    }

    @Test
    void aggregatesTranslationsAndAddsMissing() {
        List<SeriesTranslationsDto> translations = List.of(
                dto("ru", "RU", "Название", "Описание на русском"),
                dto("fr", "FR", "Le Titre", "La Description")
        );

        List<DataContentTranslation> result = mapper.aggregate(
                translations, "Original Title", "Original Overview");

        assertThat(result).hasSize(6);
        var en = findByLocale(result, "en-US");
        assertThat(en.title()).isEqualTo("Original Title");
        assertThat(en.description()).isEqualTo("Original Overview");

        var ru = findByLocale(result, "ru-RU");
        assertThat(ru.title()).isEqualTo("Название");
        assertThat(ru.description()).isEqualTo("Описание на русском");

        var fr = findByLocale(result, "fr-FR");
        assertThat(fr.title()).isEqualTo("Le Titre");
        assertThat(fr.description()).isEqualTo("La Description");
    }

    @Test
    void nullRequestFields_returnsNullPlaceholders() {
        List<DataContentTranslation> result = mapper.aggregate(
                Collections.emptyList(), null, null);

        var en = findByLocale(result, "en-US");
        assertThat(en.title()).isNull();
        assertThat(en.description()).isNull();
    }

    @Test
    void nullTranslationsList_returnsRequestPlusPlaceholders() {
        List<DataContentTranslation> result = mapper.aggregate(
                null, "Title", "Desc");

        assertThat(result).hasSize(6);
        var en = findByLocale(result, "en-US");
        assertThat(en.title()).isEqualTo("Title");
    }

    @Test
    void filtersOutLocalesNotInAllowedSets() {
        List<SeriesTranslationsDto> translations = List.of(
                dto("it", "IT", "Titolo", "Descrizione"),
                dto("ru", "RU", "Название", "Описание")
        );

        List<DataContentTranslation> result = mapper.aggregate(
                translations, "Title", "Desc");

        assertThat(result.stream().filter(t -> "it-IT".equals(t.locale()))).isEmpty();
        assertThat(findByLocale(result, "ru-RU").title()).isEqualTo("Название");
    }

    @Test
    void nullNameAndOverview_handledGracefully() {
        List<SeriesTranslationsDto> translations = List.of(
                dto("ru", "RU", null, null)
        );

        List<DataContentTranslation> result = mapper.aggregate(
                translations, "Title", "Desc");

        var ru = findByLocale(result, "ru-RU");
        assertThat(ru.title()).isNull();
        assertThat(ru.description()).isNull();
    }

    @Test
    void allLocalesPresent_noExtraPlaceholders() {
        List<SeriesTranslationsDto> translations = List.of(
                dto("ru", "RU", "Название", "Описание"),
                dto("fr", "FR", "Titre", "Description"),
                dto("es", "ES", "Título", "Descripción"),
                dto("de", "DE", "Titel", "Beschreibung"),
                dto("ja", "JP", "タイトル", "説明")
        );

        List<DataContentTranslation> result = mapper.aggregate(
                translations, "Title", "Desc");

        assertThat(result).hasSize(6);
        result.forEach(t -> {
            if (!"en-US".equals(t.locale())) {
                assertThat(t.title()).isNotNull();
                assertThat(t.description()).isNotNull();
            }
        });
    }

    private static SeriesTranslationsDto dto(String iso639, String iso3166, String name, String overview) {
        SeriesDataTranslations data = new SeriesDataTranslations();
        data.setName(name);
        data.setOverview(overview);
        SeriesTranslationsDto dto = new SeriesTranslationsDto();
        dto.setIso639(iso639);
        dto.setIso3166(iso3166);
        dto.setData(data);
        return dto;
    }

    private static DataContentTranslation findByLocale(List<DataContentTranslation> list, String locale) {
        return list.stream()
                .filter(t -> locale.equals(t.locale()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Locale " + locale + " not found"));
    }
}
