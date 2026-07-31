package com.sitefilm.etl.infrastructure.persistense.tmdb.service;

import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import com.sitefilm.etl.domain.model.content.Details;
import com.sitefilm.etl.domain.model.content.Episode;
import com.sitefilm.etl.domain.model.content.Season;
import com.sitefilm.etl.domain.model.content.SeriesDetails;
import com.sitefilm.etl.domain.model.content.enums.ContentType;
import com.sitefilm.etl.domain.model.locale.DBIso;
import com.sitefilm.etl.domain.port.repository.SeriesDetailsRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SeriesDetailsPersistenceService implements ContentDetailsPersistenceService {
    private static final String EPISODE_REQUEST_LOCALE = DBIso.ISO_EN.getCode();

    private final SeriesDetailsRepositoryPort repository;

    public SeriesDetailsPersistenceService(SeriesDetailsRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    public ContentType supports() {
        return ContentType.SERIES;
    }

    @Override
    public Map<Long, Long> saveDetails(Details details, Long contentId, Long externalId, short contentStatusId) {
        SeriesDetails seriesDetails = (SeriesDetails) details;
        repository.saveSeriesHeader(seriesDetails, contentId, contentStatusId);

        Map<Long, Long> episodeExternalToDbId = new HashMap<>();
        if (seriesDetails.seasons() == null || seriesDetails.seasons().isEmpty()) {
            return episodeExternalToDbId;
        }
        for (Season season : seriesDetails.seasons()) {
            Long seasonId = resolveOrInsertSeason(season, contentId);
            if (seasonId == null) continue;

            repository.saveSeasonTranslations(seasonId, season.translations());

            if (season.episodes() == null || season.episodes().isEmpty()) continue;
            for (Episode episode : season.episodes()) {
                if (episode.episodeNumber() == null) continue;
                Long episodeId = resolveOrInsertEpisode(episode, seasonId);
                if (episodeId == null) continue;
                if (episode.externalId() != null) {
                    episodeExternalToDbId.put(episode.externalId(), episodeId);
                }
                repository.saveEpisodeTranslations(episodeId, buildEpisodeTranslations(episode));
            }
        }
        return episodeExternalToDbId;
    }

    private Long resolveOrInsertSeason(Season season, Long contentId) {
        Long existing = repository.findSeasonId(contentId, season.seasonNumber().shortValue());
        if (existing != null) {
            return existing;
        }
        Long inserted = repository.insertSeason(season, contentId);
        if (inserted != null) {
            return inserted;
        }
        return repository.findSeasonId(contentId, season.seasonNumber().shortValue());
    }

    private Long resolveOrInsertEpisode(Episode episode, Long seasonId) {
        Long existing = repository.findEpisodeId(seasonId, episode.episodeNumber());
        if (existing != null) {
            return existing;
        }
        Long inserted = repository.insertEpisode(episode, seasonId);
        if (inserted != null) {
            return inserted;
        }
        return repository.findEpisodeId(seasonId, episode.episodeNumber());
    }

    private List<DataContentTranslation> buildEpisodeTranslations(Episode episode) {
        List<DataContentTranslation> translations = new ArrayList<>();
        translations.add(new DataContentTranslation(
                EPISODE_REQUEST_LOCALE,
                episode.name(),
                episode.overview(),
                null
        ));
        return translations;
    }
}