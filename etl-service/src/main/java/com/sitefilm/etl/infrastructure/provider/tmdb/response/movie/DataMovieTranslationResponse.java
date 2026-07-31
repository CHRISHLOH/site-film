package com.sitefilm.etl.infrastructure.provider.tmdb.response.movie;

public record DataMovieTranslationResponse(
        String locale,
        String title,
        String description,
        String plotSummary
) {
}
