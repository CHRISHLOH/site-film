package org.sitefilm.contentservice.application.service;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.dto.season.CreateSeasonCommand;
import org.sitefilm.contentservice.application.dto.season.UpdateSeasonCommand;
import org.sitefilm.contentservice.domain.port.out.DeleteSeasonPort;
import org.sitefilm.contentservice.domain.port.out.LoadSeasonPort;
import org.sitefilm.contentservice.domain.port.out.SaveSeasonPort;
import org.sitefilm.contentservice.domain.season.Episode;
import org.sitefilm.contentservice.domain.season.EpisodeTranslation;
import org.sitefilm.contentservice.domain.season.Season;
import org.sitefilm.contentservice.domain.season.SeasonTranslation;
import org.sitefilm.contentservice.presentation.advice.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Validated
public class SeasonCommandService {

    private final LoadSeasonPort loadSeasonPort;
    private final SaveSeasonPort saveSeasonPort;
    private final DeleteSeasonPort deleteSeasonPort;

    public Season create(@Valid CreateSeasonCommand cmd) {
        Season season = Season.builder()
                .contentId(cmd.contentId())
                .seasonNumber(cmd.seasonNumber())
                .posterUrl(cmd.posterUrl())
                .releaseDate(cmd.releaseDate())
                .episodesCount(cmd.episodesCount())
                .translations(toSeasonTranslations(cmd.translations()))
                .episodes(toEpisodes(cmd.episodes()))
                .build();
        return saveSeasonPort.save(season);
    }

    public Season update(Long id, @Valid UpdateSeasonCommand cmd) {
        Season existing = loadSeasonPort.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Season", id));

        existing.setSeasonNumber(cmd.seasonNumber());
        existing.setPosterUrl(cmd.posterUrl());
        existing.setReleaseDate(cmd.releaseDate());
        existing.setEpisodesCount(cmd.episodesCount());
        existing.replaceTranslations(toSeasonTranslations(cmd.translations()));
        existing.replaceEpisodes(toEpisodes(cmd.episodes()));

        return saveSeasonPort.save(existing);
    }

    public void delete(Long id) {
        deleteSeasonPort.deleteById(id);
    }

    private Set<SeasonTranslation> toSeasonTranslations(List<CreateSeasonCommand.SeasonTranslationInput> inputs) {
        if (inputs == null) return new LinkedHashSet<>();
        return inputs.stream()
                .map(i -> SeasonTranslation.builder()
                        .locale(i.locale())
                        .title(i.title())
                        .description(i.description())
                        .build())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private Set<Episode> toEpisodes(List<CreateSeasonCommand.EpisodeInput> inputs) {
        if (inputs == null) return new LinkedHashSet<>();
        return inputs.stream()
                .map(i -> Episode.builder()
                        .episodeNumber(i.episodeNumber())
                        .durationMinutes(i.durationMinutes())
                        .airDate(i.airDate())
                        .translations(toEpisodeTranslations(i.translations()))
                        .build())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private Set<EpisodeTranslation> toEpisodeTranslations(
            List<CreateSeasonCommand.EpisodeTranslationInput> inputs) {
        if (inputs == null) return new LinkedHashSet<>();
        return inputs.stream()
                .map(i -> EpisodeTranslation.builder()
                        .locale(i.locale())
                        .title(i.title())
                        .description(i.description())
                        .plotSummary(i.plotSummary())
                        .build())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}