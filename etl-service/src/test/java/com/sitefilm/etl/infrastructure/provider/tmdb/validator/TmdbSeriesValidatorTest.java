package com.sitefilm.etl.infrastructure.provider.tmdb.validator;

import com.sitefilm.etl.application.ex.ContentValidationException;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.SeasonDetailsResponse;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.SeriesDetailsResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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
        SeriesDetailsResponse series = series(null, "Test", null);
        assertThatThrownBy(() -> validator.validateAndGet(series, List.of(), Map.of()))
                .isInstanceOf(ContentValidationException.class)
                .hasMessage("externalId is null");
    }

    @Test
    void throwsWhenBothNamesNull() {
        assertThatThrownBy(() -> validator.validateAndGet(series(1L, null, null), List.of(), Map.of()))
                .isInstanceOf(ContentValidationException.class);
    }

    @Test
    void throwsWhenBothNamesBlank() {
        assertThatThrownBy(() -> validator.validateAndGet(series(1L, "  ", "  "), List.of(), Map.of()))
                .isInstanceOf(ContentValidationException.class);
    }

    @Test
    void usesOriginalNameAsFallback() {
        ValidatedSeries result = validator.validateAndGet(series(1L, null, "Original"), List.of(), Map.of());
        assertThat(result.name()).isEqualTo("Original");
        assertThat(result.originalName()).isEqualTo("Original");
    }

    @Test
    void usesNameAsFallbackForOriginal() {
        ValidatedSeries result = validator.validateAndGet(series(1L, "Name", null), List.of(), Map.of());
        assertThat(result.originalName()).isEqualTo("Name");
        assertThat(result.name()).isEqualTo("Name");
    }

    @Test
    void passesThroughAllFields() {
        SeriesDetailsResponse series = series(1399L, "Game of Thrones", "Game of Thrones");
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
    void passesThroughOriginalLanguage() {
        SeriesDetailsResponse series = series(1399L, "Game of Thrones", "Game of Thrones");
        series.setOriginalLanguage("en");

        ValidatedSeries result = validator.validateAndGet(series, List.of(), Map.of());

        assertThat(result.originalLanguage()).isEqualTo("en");
    }

    @Test
    void nullCollections_defaultToEmpty() {
        ValidatedSeries result = validator.validateAndGet(series(1L, "Test", null), List.of(), Map.of());
        assertThat(result.genres()).isEmpty();
        assertThat(result.countries()).isEmpty();
        assertThat(result.languages()).isEmpty();
        assertThat(result.seasonDetails()).isEmpty();
        assertThat(result.episodeDetails()).isEmpty();
    }

    @Test
    void collectSeasonDetails_buildsMap() {
        ValidatedSeries result = validator.validateAndGet(series(1L, "Test", null),
                List.of(season(1, "Season 1"), season(2, "Season 2")), Map.of());

        assertThat(result.seasonDetails()).hasSize(2);
        assertThat(result.seasonDetails().get(1).getName()).isEqualTo("Season 1");
        assertThat(result.seasonDetails().get(2).getName()).isEqualTo("Season 2");
    }

    @Test
    void collectSeasonDetails_skipsNullSeasonNumber() {
        ValidatedSeries result = validator.validateAndGet(series(1L, "Test", null),
                List.of(season(null, "Bad"), season(1, "Season 1")), Map.of());

        assertThat(result.seasonDetails()).hasSize(1);
    }

    @Test
    void nullSeasonResponses_emptyMap() {
        ValidatedSeries result = validator.validateAndGet(series(1L, "Test", null), null, Map.of());
        assertThat(result.seasonDetails()).isEmpty();
    }

    @Test
    void nullEpisodeDetails_emptyMap() {
        ValidatedSeries result = validator.validateAndGet(series(1L, "Test", null), List.of(), null);
        assertThat(result.episodeDetails()).isEmpty();
    }

    private static SeriesDetailsResponse series(Long id, String name, String originalTitle) {
        SeriesDetailsResponse s = new SeriesDetailsResponse();
        s.setExternalId(id);
        s.setName(name);
        s.setOriginalTitle(originalTitle);
        return s;
    }

    private static SeasonDetailsResponse season(Integer number, String name) {
        SeasonDetailsResponse s = new SeasonDetailsResponse();
        s.setSeasonNumber(number);
        s.setName(name);
        return s;
    }
}
