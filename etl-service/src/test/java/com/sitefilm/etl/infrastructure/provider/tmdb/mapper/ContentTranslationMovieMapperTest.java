package com.sitefilm.etl.infrastructure.provider.tmdb.mapper;

import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import com.sitefilm.etl.domain.service.LocaleRegistry;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.MovieTranslationDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.movie.DataMovieTranslationResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ContentTranslationMovieMapperTest {

    private ContentTranslationMovieMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new ContentTranslationMovieMapper(new LocaleRegistry());
    }

    @Test
    void aggregatesTranslationsAndAddsMissing() {
        List<MovieTranslationDto> translations = List.of(
                dto("ru", "RU", "Название", "Описание"),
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
        assertThat(ru.description()).isEqualTo("Описание");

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
    void filtersOutLocalesNotInAllowedSets() {
        List<MovieTranslationDto> translations = List.of(
                dto("it", "IT", "Titolo", "Descrizione"),
                dto("ru", "RU", "Название", "Описание")
        );

        List<DataContentTranslation> result = mapper.aggregate(
                translations, "Title", "Desc");

        assertThat(result.stream().filter(t -> "it-IT".equals(t.locale()))).isEmpty();
        assertThat(findByLocale(result, "ru-RU").title()).isEqualTo("Название");
    }

    @Test
    void nullTitleAndDescription_handledGracefully() {
        List<MovieTranslationDto> translations = List.of(
                dto("ru", "RU", null, null)
        );

        List<DataContentTranslation> result = mapper.aggregate(
                translations, "Title", "Desc");

        var ru = findByLocale(result, "ru-RU");
        assertThat(ru.title()).isNull();
        assertThat(ru.description()).isNull();
    }

    private static MovieTranslationDto dto(String iso639, String iso3166, String title, String description) {
        return new MovieTranslationDto(null, iso3166, iso639,
                new DataMovieTranslationResponse(null, title, description, null));
    }

    private static DataContentTranslation findByLocale(List<DataContentTranslation> list, String locale) {
        return list.stream()
                .filter(t -> locale.equals(t.locale()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Locale " + locale + " not found"));
    }
}
