package com.sitefilm.etl.infrastructure.provider.tmdb.mapper;

import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import com.sitefilm.etl.domain.service.LocaleRegistry;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.MovieTranslationDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.movie.DataMovieTranslationResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static com.sitefilm.etl.infrastructure.provider.tmdb.mapper.TranslationTestSupport.findContentByLocale;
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
        var en = findContentByLocale(result, "en-US");
        assertThat(en.title()).isEqualTo("Original Title");
        assertThat(en.description()).isEqualTo("Original Overview");

        var ru = findContentByLocale(result, "ru-RU");
        assertThat(ru.title()).isEqualTo("Название");
        assertThat(ru.description()).isEqualTo("Описание");

        var fr = findContentByLocale(result, "fr-FR");
        assertThat(fr.title()).isEqualTo("Le Titre");
        assertThat(fr.description()).isEqualTo("La Description");
    }

    @Test
    void nullRequestFields_returnsNullPlaceholders() {
        List<DataContentTranslation> result = mapper.aggregate(
                Collections.emptyList(), null, null);

        var en = findContentByLocale(result, "en-US");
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
        assertThat(findContentByLocale(result, "ru-RU").title()).isEqualTo("Название");
    }

    @Test
    void nullTitleAndDescription_handledGracefully() {
        List<MovieTranslationDto> translations = List.of(
                dto("ru", "RU", null, null)
        );

        List<DataContentTranslation> result = mapper.aggregate(
                translations, "Title", "Desc");

        var ru = findContentByLocale(result, "ru-RU");
        assertThat(ru.title()).isNull();
        assertThat(ru.description()).isNull();
    }

    @Test
    void nullData_handledGracefully() {
        List<MovieTranslationDto> translations = List.of(new MovieTranslationDto(null, "RU", "ru", null));

        List<DataContentTranslation> result = mapper.aggregate(translations, "Title", "Desc");

        var ru = findContentByLocale(result, "ru-RU");
        assertThat(ru.title()).isNull();
        assertThat(ru.description()).isNull();
    }

    private static MovieTranslationDto dto(String iso639, String iso3166, String title, String description) {
        return new MovieTranslationDto(null, iso3166, iso639,
                new DataMovieTranslationResponse(null, title, description, null));
    }

    }
