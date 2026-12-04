package com.sitefilm.etl.infrastructure.provider.tmdb.validator;

import com.sitefilm.etl.application.ex.ContentValidationException;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.movie.MovieDetailsResponseDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.movie.ReleaseDatesResponse;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TmdbMovieValidatorTest {

    private final TmdbMovieValidator validator = new TmdbMovieValidator();

    @Test
    void throwsWhenExternalIdIsNull() {
        MovieDetailsResponseDto movie = movie(null, "Test", "Test");
        assertThatThrownBy(() -> validator.validateResponseAndGet(movie))
                .isInstanceOf(ContentValidationException.class)
                .hasMessage("externalId is null");
    }

    @Test
    void throwsWhenBothNamesNull() {
        assertThatThrownBy(() -> validator.validateResponseAndGet(movie(1L, null, null)))
                .isInstanceOf(ContentValidationException.class);
    }

    @Test
    void throwsWhenBothNamesBlank() {
        assertThatThrownBy(() -> validator.validateResponseAndGet(movie(1L, "  ", "  ")))
                .isInstanceOf(ContentValidationException.class);
    }

    @Test
    void usesOriginalTitleAsFallback() {
        ValidatedMovie result = validator.validateResponseAndGet(movie(1L, null, "Original"));
        assertThat(result.title()).isEqualTo("Original");
        assertThat(result.originalTitle()).isEqualTo("Original");
    }

    @Test
    void usesTitleAsFallbackForOriginal() {
        ValidatedMovie result = validator.validateResponseAndGet(movie(1L, "Title", null));
        assertThat(result.title()).isEqualTo("Title");
        assertThat(result.originalTitle()).isEqualTo("Title");
    }

    @Test
    void passesThroughFields() {
        MovieDetailsResponseDto movie = movie(550L, "Fight Club", "Fight Club");
        movie.setOverview("Overview");
        movie.setStatus("Released");
        movie.setBudget(63_000_000L);
        movie.setRevenue(100_853_753L);
        movie.setDuration((short) 139);
        movie.setReleaseDate(java.time.LocalDate.of(1999, 10, 15));

        ValidatedMovie result = validator.validateResponseAndGet(movie);

        assertThat(result.externalId()).isEqualTo(550L);
        assertThat(result.status()).isEqualTo("Released");
        assertThat(result.budget()).isEqualTo(63_000_000L);
        assertThat(result.revenue()).isEqualTo(100_853_753L);
        assertThat(result.duration()).isEqualTo((short) 139);
    }

    @Test
    void passesThroughPosterAndReleaseDates() {
        MovieDetailsResponseDto movie = movie(550L, "Fight Club", "Fight Club");
        movie.setPosterPath("/poster.jpg");
        movie.setReleaseDates(new ReleaseDatesResponse(java.util.List.of(
                new ReleaseDatesResponse.CountryReleaseDates("US", java.util.List.of(
                        new ReleaseDatesResponse.ReleaseDateEntry("R"))))));

        ValidatedMovie result = validator.validateResponseAndGet(movie);

        assertThat(result.posterPath()).isEqualTo("/poster.jpg");
        assertThat(result.releaseDates().results().getFirst().iso31661()).isEqualTo("US");
        assertThat(result.releaseDates().results().getFirst().releaseDates().getFirst().certification()).isEqualTo("R");
    }

    @Test
    void nullCollections_defaultToEmpty() {
        ValidatedMovie result = validator.validateResponseAndGet(movie(1L, "Test", "Test"));
        assertThat(result.genres()).isEmpty();
        assertThat(result.countries()).isEmpty();
        assertThat(result.spokenLanguages()).isEmpty();
    }

    @Test
    void keepsTitleAndOriginalTitleInTheirOwnFields() {
        ValidatedMovie result = validator.validateResponseAndGet(movie(496243L, "Parasite", "기생충"));
        assertThat(result.title()).isEqualTo("Parasite");
        assertThat(result.originalTitle()).isEqualTo("기생충");
    }

    @Test
    void passesThroughOriginalLanguage() {
        MovieDetailsResponseDto movie = movie(550L, "Fight Club", "Fight Club");
        movie.setOriginalLanguage("en");

        ValidatedMovie result = validator.validateResponseAndGet(movie);

        assertThat(result.originalLanguage()).isEqualTo("en");
    }

    private static MovieDetailsResponseDto movie(Long id, String title, String originalTitle) {
        return new MovieDetailsResponseDto(id, originalTitle, title, null, null,
                null, null, null, null, null, null, null, null, null, null, null, null);
    }
}
