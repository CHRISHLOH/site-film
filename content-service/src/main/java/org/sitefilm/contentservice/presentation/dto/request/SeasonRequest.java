package org.sitefilm.contentservice.presentation.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record SeasonRequest(
        @NotNull Long contentId,
        @NotNull Short seasonNumber,
        String posterUrl,
        LocalDate releaseDate,
        Short episodesCount,
        @Valid List<SeasonTranslationInput> translations,
        @Valid List<EpisodeInput> episodes
) {
    public record SeasonTranslationInput(
            @NotBlank String locale,
            String title,
            String description
    ) {}

    public record EpisodeInput(
            Integer episodeNumber,
            Integer durationMinutes,
            LocalDate airDate,
            @Valid List<TitleTranslationInput> translations
    ) {}

    public record TitleTranslationInput(
            @NotBlank String locale,
            String title,
            String description,
            String plotSummary
    ) {}
}