package org.sitefilm.contentservice.application.dto.season;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record UpdateSeasonCommand(
        @NotNull Short seasonNumber,
        String posterUrl,
        LocalDate releaseDate,
        Short episodesCount,
        @Valid List<CreateSeasonCommand.SeasonTranslationInput> translations,
        @Valid List<CreateSeasonCommand.EpisodeInput> episodes
) {}