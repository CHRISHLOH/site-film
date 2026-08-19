package com.sitefilm.etl.domain.model.content;

import java.time.LocalDate;

public record AnimeDetails(
        Integer episodes,
        Integer duration,
        String season,
        Integer seasonYear,
        String format,
        String source,
        String trailerId,
        String trailerSite,
        LocalDate startDate,
        LocalDate endDate,
        Integer averageScore,
        Integer popularity
) implements Details {
}
