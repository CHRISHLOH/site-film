package org.sitefilm.contentservice.presentation.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record UpdateMovieRequest(
        @NotBlank String originalTitle,
        @NotBlank String contentType,
        String posterUrl,
        String status,
        @Size(max = 5) String ageRating,
        Long externalId,
        String source,
        @Valid List<CreateMovieRequest.TranslationInput> translations,
        @Valid CreateMovieRequest.MovieDetailInput movieDetail,
        @Valid CreateMovieRequest.SeriesDetailInput seriesDetail,
        List<Long> genreIds,
        List<Long> countryIds
) {}