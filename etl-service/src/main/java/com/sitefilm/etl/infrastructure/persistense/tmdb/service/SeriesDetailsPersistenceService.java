package com.sitefilm.etl.infrastructure.persistense.tmdb.service;

import com.sitefilm.etl.application.collector.MissingTranslationProcessor;
import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import com.sitefilm.etl.domain.model.content.Details;
import com.sitefilm.etl.domain.model.content.Episode;
import com.sitefilm.etl.domain.model.content.Season;
import com.sitefilm.etl.domain.model.content.SeriesDetails;
import com.sitefilm.etl.domain.model.content.enums.ContentType;
import com.sitefilm.etl.domain.model.ref.EpisodeInsertRow;
import com.sitefilm.etl.domain.model.ref.EpisodeTranslationRow;
import com.sitefilm.etl.domain.model.ref.SeasonTranslationRow;
import com.sitefilm.etl.domain.port.repository.SeriesDetailsRepositoryPort;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordsRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class SeriesDetailsPersistenceService implements ContentDetailsPersistenceService {

    private final SeriesDetailsRepositoryPort repository;
    private final FailedRecordsRepository failureRecordsRepository;
    private final FailedRecordFactory failedRecordFactory;
    private final MissingTranslationProcessor missingTranslationProcessor;

    public SeriesDetailsPersistenceService(SeriesDetailsRepositoryPort repository,
                                           FailedRecordsRepository failureRecordsRepository,
                                           FailedRecordFactory failedRecordFactory,
                                           MissingTranslationProcessor missingTranslationProcessor) {
        this.repository = repository;
        this.failureRecordsRepository = failureRecordsRepository;
        this.failedRecordFactory = failedRecordFactory;
        this.missingTranslationProcessor = missingTranslationProcessor;
    }

    @Override
    public ContentType supports() {
        return ContentType.SERIES;
    }

    @Override
    public void saveDetails(Details details, Long contentId, Long externalId) {
        SeriesDetails seriesDetails = (SeriesDetails) details;
        try {
            persist(seriesDetails, contentId);
        } catch (DataIntegrityViolationException e) {
            log.error("Ошибка сохранения деталей сериала контента {} (externalId={})", contentId, externalId, e);
            failureRecordsRepository.saveFailedRecord(
                    failedRecordFactory.getSaveSeriesDetailsFailedRecord(seriesDetails, externalId, e)
            );
        } catch (DataAccessException e) {
            log.error("Неожиданная ошибка БД при сохранении деталей сериала контента {} (externalId={})", contentId, externalId, e);
            failureRecordsRepository.saveFailedRecord(
                    failedRecordFactory.getSaveSeriesDetailsFailedRecord(seriesDetails, externalId, e)
            );
            throw e;
        }
    }

    private void persist(SeriesDetails seriesDetails, Long contentId) {
        repository.saveSeriesDetails(seriesDetails, contentId);

        List<Season> seasons = seriesDetails.seasons();
        if (seasons == null || seasons.isEmpty()) {
            return;
        }
        List<Season> validSeasons = seasons.stream()
                .filter(s -> s.seasonNumber() != null)
                .toList();
        if (validSeasons.isEmpty()) {
            return;
        }

        repository.insertSeasons(validSeasons, contentId);
        Map<Short, Long> seasonIdsByNumber = repository.findSeasonIds(contentId);

        List<EpisodeInsertRow> episodeInsertRows = new ArrayList<>();
        List<SeasonTranslationRow> seasonTranslationRows = new ArrayList<>();
        for (Season season : validSeasons) {
            Long seasonId = seasonIdsByNumber.get(season.seasonNumber().shortValue());
            if (seasonId == null) {
                log.warn("Сезон #{} контента {} could not be resolved to a DB id; skipping it together with its episodes and translations",
                        season.seasonNumber(), contentId);
                continue;
            }
            if (season.translations() != null) {
                for (DataContentTranslation t : season.translations()) {
                    seasonTranslationRows.add(SeasonTranslationRow.of(seasonId, t));
                }
                missingTranslationProcessor.saveMissingSeasonTranslations(season.translations(), seasonId);
            }
            if (season.episodes() == null) continue;
            season.episodes().stream()
                    .filter(e -> e.episodeNumber() != null)
                    .forEach(e -> episodeInsertRows.add(EpisodeInsertRow.of(seasonId, e)));
        }

        repository.insertEpisodes(episodeInsertRows);
        repository.saveSeasonTranslations(seasonTranslationRows);

        Map<Long, Long> episodeDbIdsByExternalId = repository.findEpisodeIdsByExternalId(contentId);
        if (episodeDbIdsByExternalId.isEmpty()) {
            return;
        }

        List<EpisodeTranslationRow> episodeTranslationRows = new ArrayList<>();
        for (Season season : validSeasons) {
            if (season.episodes() == null) continue;
            for (Episode episode : season.episodes()) {
                if (episode.externalId() == null) continue;
                Long episodeDbId = episodeDbIdsByExternalId.get(episode.externalId());
                if (episodeDbId == null) {
                    log.warn("Episode {} (externalId={}) of content {} could not be resolved to a DB id; skipping its translations",
                            episode.episodeNumber(), episode.externalId(), contentId);
                    continue;
                }
                if (episode.translations() == null) continue;
                for (DataContentTranslation t : episode.translations()) {
                    episodeTranslationRows.add(EpisodeTranslationRow.of(episodeDbId, t));
                }
                missingTranslationProcessor.saveMissingEpisodeTranslations(episode.translations(), episodeDbId);
            }
        }
        repository.saveEpisodeTranslations(episodeTranslationRows);
    }
}