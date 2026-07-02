package org.sitefilm.contentservice.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import org.sitefilm.contentservice.domain.season.Episode;
import org.sitefilm.contentservice.domain.season.EpisodeTranslation;
import org.sitefilm.contentservice.domain.season.Season;
import org.sitefilm.contentservice.domain.season.SeasonTranslation;
import org.sitefilm.contentservice.infrastructure.persistence.entity.EpisodeEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.EpisodeTranslationEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.SeasonEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.SeasonTranslationEntity;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class SeasonEntityMapper {

    public SeasonEntity toEntity(Season domain, SeasonEntity existing) {
        Instant now = Instant.now();
        SeasonEntity entity = existing != null ? existing : new SeasonEntity();
        entity.setContentId(domain.getContentId());
        entity.setSeasonNumber(domain.getSeasonNumber());
        entity.setPosterUrl(domain.getPosterUrl());
        entity.setReleaseDate(domain.getReleaseDate());
        entity.setEpisodesCount(domain.getEpisodesCount());
        entity.setUpdatedAt(now);
        return entity;
    }

    public Season toDomain(SeasonEntity entity,
                           List<SeasonTranslationEntity> translations,
                           List<EpisodeEntity> episodes,
                           Map<Long, List<EpisodeTranslationEntity>> episodeTranslationsByEpisode) {
        return Season.builder()
                .id(entity.getId())
                .contentId(entity.getContentId())
                .seasonNumber(entity.getSeasonNumber())
                .posterUrl(entity.getPosterUrl())
                .releaseDate(entity.getReleaseDate())
                .episodesCount(entity.getEpisodesCount())
                .translations(toSeasonTranslations(translations))
                .episodes(toEpisodes(episodes, episodeTranslationsByEpisode))
                .build();
    }

    public SeasonTranslationEntity toSeasonTranslationEntity(Long seasonId, SeasonTranslation domain) {
        Instant now = Instant.now();
        return SeasonTranslationEntity.builder()
                .id(SeasonTranslationEntity.Id.builder()
                        .seasonId(seasonId)
                        .locale(domain.getLocale())
                        .build())
                .title(domain.getTitle())
                .description(domain.getDescription())
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public EpisodeEntity toEpisodeEntity(Long seasonId, Episode domain, EpisodeEntity existing) {
        Instant now = Instant.now();
        EpisodeEntity entity = existing != null ? existing : new EpisodeEntity();
        entity.setSeasonId(seasonId);
        entity.setEpisodeNumber(domain.getEpisodeNumber());
        entity.setDurationMinutes(domain.getDurationMinutes());
        entity.setAirDate(domain.getAirDate());
        entity.setUpdatedAt(now);
        return entity;
    }

    public EpisodeTranslationEntity toEpisodeTranslationEntity(Long episodeId, EpisodeTranslation domain) {
        Instant now = Instant.now();
        return EpisodeTranslationEntity.builder()
                .id(EpisodeTranslationEntity.Id.builder()
                        .episodeId(episodeId)
                        .locale(domain.getLocale())
                        .build())
                .title(domain.getTitle())
                .description(domain.getDescription())
                .plotSummary(domain.getPlotSummary())
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    private Set<SeasonTranslation> toSeasonTranslations(List<SeasonTranslationEntity> entities) {
        if (entities == null) return new LinkedHashSet<>();
        return entities.stream()
                .map(e -> SeasonTranslation.builder()
                        .locale(e.getId().getLocale())
                        .title(e.getTitle())
                        .description(e.getDescription())
                        .build())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private Set<Episode> toEpisodes(List<EpisodeEntity> entities,
                                    Map<Long, List<EpisodeTranslationEntity>> translationsByEpisode) {
        if (entities == null) return new LinkedHashSet<>();
        return entities.stream()
                .map(e -> Episode.builder()
                        .id(e.getId())
                        .seasonId(e.getSeasonId())
                        .episodeNumber(e.getEpisodeNumber())
                        .durationMinutes(e.getDurationMinutes())
                        .airDate(e.getAirDate())
                        .translations(toEpisodeTranslations(
                                translationsByEpisode.getOrDefault(e.getId(), List.of())))
                        .build())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private Set<EpisodeTranslation> toEpisodeTranslations(List<EpisodeTranslationEntity> entities) {
        if (entities == null) return new LinkedHashSet<>();
        return entities.stream()
                .map(e -> EpisodeTranslation.builder()
                        .locale(e.getId().getLocale())
                        .title(e.getTitle())
                        .description(e.getDescription())
                        .plotSummary(e.getPlotSummary())
                        .build())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}