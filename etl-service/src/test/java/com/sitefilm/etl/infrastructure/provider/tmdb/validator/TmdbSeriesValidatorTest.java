package com.sitefilm.etl.infrastructure.provider.tmdb.validator;

import com.sitefilm.etl.application.ex.ContentValidationException;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.EpisodeDetailsResponse;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.SeasonDetailsResponse;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.SeriesDetailsResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TmdbSeriesValidatorTest {

    private TmdbSeriesValidator validator;

    @BeforeEach
    void setUp() {
        validator = new TmdbSeriesValidator();
    }

    @Test
    void throwsWhenExternalIdIsNull() {
        SeriesDetailsResponse series = new SeriesDetailsResponse();
        series.setName("Test");

        assertThatThrownBy(() -> validator.validateAndGet(series, List.of(), Map.of()))
                .isInstanceOf(ContentValidationException.class)
                .hasMessage("externalId is null");
    }

    @Test
    void throwsWhenBothNamesNull() {
        SeriesDetailsResponse series = new SeriesDetailsResponse();
        series.setExternalId(1L);

        assertThatThrownBy(() -> validator.validateAndGet(series, List.of(), Map.of()))
                .isInstanceOf(ContentValidationException.class);
    }

    @Test
    void throwsWhenBothNamesBlank() {
        SeriesDetailsResponse series = new SeriesDetailsResponse();
        series.setExternalId(1L);
        series.setName("  ");
        series.setOriginalTitle("  ");

        assertThatThrownBy(() -> validator.validateAndGet(series, List.of(), Map.of()))
                .isInstanceOf(ContentValidationException.class);
    }

    @Test
    void usesOriginalNameAsFallback() {
        SeriesDetailsResponse series = new SeriesDetailsResponse();
        series.setExternalId(1L);
        series.setName(null);
        series.setOriginalTitle("Original");

        ValidatedSeries result = validator.validateAndGet(series, List.of(), Map.of());

        assertThat(result.name()).isEqualTo("Original");
        assertThat(result.originalName()).isEqualTo("Original");
    }

    @Test
    void usesNameAsFallbackForOriginal() {
        SeriesDetailsResponse series = new SeriesDetailsResponse();
        series.setExternalId(1L);
        series.setName("Name");
        series.setOriginalTitle(null);

        ValidatedSeries result = validator.validateAndGet(series, List.of(), Map.of());

        assertThat(result.originalName()).isEqualTo("Name");
        assertThat(result.name()).isEqualTo("Name");
    }

    @Test
    void passesThroughAllFields() {
        SeriesDetailsResponse series = new SeriesDetailsResponse();
        series.setExternalId(1399L);
        series.setName("Game of Thrones");
        series.setOriginalTitle("Game of Thrones");
        series.setOverview("Overview");
        series.setStatus("Returning Series");
        series.setPosterPath("/poster.jpg");
        series.setType("Scripted");
        series.setNumberOfSeasons(8);
        series.setNumberOfEpisodes(73);
        series.setEpisodeRunTime(List.of(60));
        series.setFirstAirDate(java.time.LocalDate.of(2011, 4, 17));
        series.setLastAirDate(java.time.LocalDate.of(2019, 5, 19));

        ValidatedSeries result = validator.validateAndGet(series, List.of(), Map.of());

        assertThat(result.externalId()).isEqualTo(1399L);
        assertThat(result.status()).isEqualTo("Returning Series");
        assertThat(result.posterPath()).isEqualTo("/poster.jpg");
        assertThat(result.type()).isEqualTo("Scripted");
        assertThat(result.numberOfSeasons()).isEqualTo(8);
        assertThat(result.numberOfEpisodes()).isEqualTo(73);
        assertThat(result.episodeRunTime()).containsExactly(60);
    }

    @Test
    void nullCollections_defaultToEmpty() {
        SeriesDetailsResponse series = new SeriesDetailsResponse();
        series.setExternalId(1L);
        series.setName("Test");

        ValidatedSeries result = validator.validateAndGet(series, List.of(), Map.of());

        assertThat(result.genres()).isEmpty();
        assertThat(result.countries()).isEmpty();
        assertThat(result.languages()).isEmpty();
        assertThat(result.seasonDetails()).isEmpty();
        assertThat(result.episodeDetails()).isEmpty();
    }

    @Test
    void collectSeasonDetails_buildsMap() {
        SeasonDetailsResponse s1 = new SeasonDetailsResponse();
        s1.setSeasonNumber(1);
        s1.setName("Season 1");

        SeasonDetailsResponse s2 = new SeasonDetailsResponse();
        s2.setSeasonNumber(2);
        s2.setName("Season 2");

        SeriesDetailsResponse series = new SeriesDetailsResponse();
        series.setExternalId(1L);
        series.setName("Test");

        ValidatedSeries result = validator.validateAndGet(series, List.of(s1, s2), Map.of());

        assertThat(result.seasonDetails()).hasSize(2);
        assertThat(result.seasonDetails().get(1).getName()).isEqualTo("Season 1");
        assertThat(result.seasonDetails().get(2).getName()).isEqualTo("Season 2");
    }

    @Test
    void collectSeasonDetails_skipsNullSeasonNumber() {
        SeasonDetailsResponse s1 = new SeasonDetailsResponse();
        s1.setSeasonNumber(null);

        SeasonDetailsResponse s2 = new SeasonDetailsResponse();
        s2.setSeasonNumber(1);
        s2.setName("Season 1");

        SeriesDetailsResponse series = new SeriesDetailsResponse();
        series.setExternalId(1L);
        series.setName("Test");

        ValidatedSeries result = validator.validateAndGet(series, List.of(s1, s2), Map.of());

        assertThat(result.seasonDetails()).hasSize(1);
    }

    @Test
    void nullSeasonResponses_emptyMap() {
        SeriesDetailsResponse series = new SeriesDetailsResponse();
        series.setExternalId(1L);
        series.setName("Test");

        ValidatedSeries result = validator.validateAndGet(series, null, Map.of());

        assertThat(result.seasonDetails()).isEmpty();
    }

    @Test
    void nullEpisodeDetails_emptyMap() {
        SeriesDetailsResponse series = new SeriesDetailsResponse();
        series.setExternalId(1L);
        series.setName("Test");

        ValidatedSeries result = validator.validateAndGet(series, List.of(), null);

        assertThat(result.episodeDetails()).isEmpty();
    }
}
