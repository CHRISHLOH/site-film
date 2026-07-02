package org.sitefilm.contentservice.presentation.dto.response;

import java.time.LocalDate;
import java.util.List;

public record SeasonResponse(
        Long id,
        Long contentId,
        Short seasonNumber,
        String posterUrl,
        LocalDate releaseDate,
        Short episodesCount,
        List<SeasonTranslationView> translations,
        List<EpisodeResponse> episodes
) {
    public record SeasonTranslationView(String locale, String title, String description) {}

    public record EpisodeResponse(
            Long id,
            Integer episodeNumber,
            Integer durationMinutes,
            LocalDate airDate,
            List<EpisodeTranslationView> translations
    ) {
        public record EpisodeTranslationView(String locale, String title, String description, String plotSummary) {}
    }
}