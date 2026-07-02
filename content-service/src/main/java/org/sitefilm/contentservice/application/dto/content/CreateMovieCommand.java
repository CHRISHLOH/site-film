package org.sitefilm.contentservice.application.dto.content;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.sitefilm.contentservice.domain.enums.ContentStatus;
import org.sitefilm.contentservice.domain.enums.ContentType;
import org.sitefilm.contentservice.domain.enums.Source;

import java.util.List;

public record CreateMovieCommand(
        @NotBlank String originalTitle,
        @NotNull ContentType contentType,
        String posterUrl,
        ContentStatus status,
        String ageRating,
        Long externalId,
        Source source,
        @Valid List<ContentTranslationInput> translations,
        @Valid MovieDetailInput movieDetail,
        @Valid SeriesDetailInput seriesDetail,
        List<Long> genreIds,
        List<Long> countryIds
) {
    public record ContentTranslationInput(
            @NotBlank String locale,
            String title,
            String description,
            String plotSummary
    ) {}

    public record MovieDetailInput(
            Long budget,
            Long boxOffice,
            Short duration,
            java.time.LocalDate releaseDate
    ) {}

    public record SeriesDetailInput(
            java.time.LocalDate firstAirDate,
            Integer totalSeasons,
            Integer totalEpisodes,
            Short averageEpisodeDuration,
            java.time.LocalDate endDate,
            Short seriesStatus,
            Short seriesType
    ) {}
}