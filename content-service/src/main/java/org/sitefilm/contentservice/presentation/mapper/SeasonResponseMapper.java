package org.sitefilm.contentservice.presentation.mapper;

import org.springframework.stereotype.Component;

import org.sitefilm.contentservice.domain.season.Episode;
import org.sitefilm.contentservice.domain.season.EpisodeTranslation;
import org.sitefilm.contentservice.domain.season.Season;
import org.sitefilm.contentservice.domain.season.SeasonTranslation;
import org.sitefilm.contentservice.presentation.dto.response.SeasonResponse;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class SeasonResponseMapper {

    public SeasonResponse toResponse(Season season) {
        return new SeasonResponse(
                season.getId(),
                season.getContentId(),
                season.getSeasonNumber(),
                season.getPosterUrl(),
                season.getReleaseDate(),
                season.getEpisodesCount(),
                toSeasonTranslationViews(season.getTranslations()),
                toEpisodeResponses(season.getEpisodes())
        );
    }

    private List<SeasonResponse.SeasonTranslationView> toSeasonTranslationViews(Set<SeasonTranslation> translations) {
        if (translations == null) return List.of();
        return translations.stream()
                .map(t -> new SeasonResponse.SeasonTranslationView(t.getLocale(), t.getTitle(), t.getDescription()))
                .collect(Collectors.toList());
    }

    private List<SeasonResponse.EpisodeResponse> toEpisodeResponses(Set<Episode> episodes) {
        if (episodes == null) return List.of();
        return episodes.stream()
                .map(e -> new SeasonResponse.EpisodeResponse(
                        e.getId(),
                        e.getEpisodeNumber(),
                        e.getDurationMinutes(),
                        e.getAirDate(),
                        toEpisodeTranslationViews(e.getTranslations())
                ))
                .collect(Collectors.toList());
    }

    private List<SeasonResponse.EpisodeResponse.EpisodeTranslationView> toEpisodeTranslationViews(
            Set<EpisodeTranslation> translations) {
        if (translations == null) return List.of();
        return translations.stream()
                .map(t -> new SeasonResponse.EpisodeResponse.EpisodeTranslationView(
                        t.getLocale(), t.getTitle(), t.getDescription(), t.getPlotSummary()))
                .collect(Collectors.toList());
    }
}