package org.sitefilm.contentservice.application.dto.season;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record CreateSeasonCommand(
        @NotNull Long contentId,
        @NotNull Short seasonNumber,
        String posterUrl,
        LocalDate releaseDate,
        Short episodesCount,
        @Valid List<SeasonTranslationInput> translations,
        @Valid List<EpisodeInput> episodes
) {
    public record SeasonTranslationInput(
            @jakarta.validation.constraints.NotBlank String locale,
            String title,
            String description
    ) {}

    public record EpisodeInput(
            Integer episodeNumber,
            Integer durationMinutes,
            LocalDate airDate,
            @Valid List<EpisodeTranslationInput> translations
    ) {}

    public record EpisodeTranslationInput(
            @jakarta.validation.constraints.NotBlank String locale,
            String title,
            String description,
            String plotSummary
    ) {}
}