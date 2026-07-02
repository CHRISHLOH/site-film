package org.sitefilm.contentservice.presentation.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record CreateMovieRequest(
        @NotBlank String originalTitle,
        @NotBlank String contentType,
        String posterUrl,
        String status,
        @Size(max = 5) String ageRating,
        Long externalId,
        String source,
        @Valid List<TranslationInput> translations,
        @Valid MovieDetailInput movieDetail,
        @Valid SeriesDetailInput seriesDetail,
        List<Long> genreIds,
        List<Long> countryIds
) {
    public record TranslationInput(
            @NotBlank String locale,
            String title,
            String description,
            String plotSummary
    ) {}

    public record MovieDetailInput(
            Long budget,
            Long boxOffice,
            Short duration,
            LocalDate releaseDate
    ) {}

    public record SeriesDetailInput(
            LocalDate firstAirDate,
            Integer totalSeasons,
            Integer totalEpisodes,
            Short averageEpisodeDuration,
            LocalDate endDate,
            Short seriesStatus,
            Short seriesType
    ) {}
}