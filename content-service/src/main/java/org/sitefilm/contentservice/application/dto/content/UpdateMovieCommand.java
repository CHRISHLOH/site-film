package org.sitefilm.contentservice.application.dto.content;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.sitefilm.contentservice.domain.enums.ContentStatus;
import org.sitefilm.contentservice.domain.enums.ContentType;
import org.sitefilm.contentservice.domain.enums.Source;

import java.util.List;

public record UpdateMovieCommand(
        @NotBlank String originalTitle,
        @NotNull ContentType contentType,
        String posterUrl,
        ContentStatus status,
        String ageRating,
        Long externalId,
        Source source,
        @Valid List<CreateMovieCommand.ContentTranslationInput> translations,
        @Valid CreateMovieCommand.MovieDetailInput movieDetail,
        @Valid CreateMovieCommand.SeriesDetailInput seriesDetail,
        List<Long> genreIds,
        List<Long> countryIds
) {}