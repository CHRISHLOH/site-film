package org.sitefilm.contentservice.presentation.dto.response;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public record MovieResponse(
        Long id,
        String originalTitle,
        String contentType,
        String status,
        String posterUrl,
        String ageRating,
        Long externalId,
        String source,
        Instant createdAt,
        Instant updatedAt,
        LocalDate releaseDate,
        Short duration,
        Long budget,
        Long boxOffice,
        LocalDate firstAirDate,
        LocalDate endDate,
        Integer totalSeasons,
        Integer totalEpisodes,
        Short averageEpisodeDuration,
        Short seriesStatus,
        Short seriesType,
        Set<Long> genreIds,
        Set<Long> countryIds,
        List<TranslationView> translations
) {
    public record TranslationView(
            String locale,
            String title,
            String description,
            String plotSummary
    ) {}
}