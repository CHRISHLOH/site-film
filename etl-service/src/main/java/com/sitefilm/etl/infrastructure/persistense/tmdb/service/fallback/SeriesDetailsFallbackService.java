package com.sitefilm.etl.infrastructure.persistense.tmdb.service.fallback;

import com.sitefilm.etl.application.collector.MissingTranslationProcessor;
import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import com.sitefilm.etl.domain.model.content.Episode;
import com.sitefilm.etl.domain.model.content.Season;
import com.sitefilm.etl.domain.model.content.SeriesDetails;
import com.sitefilm.etl.domain.model.ref.EpisodeInsertRow;
import com.sitefilm.etl.domain.model.ref.EpisodeTranslationRow;
import com.sitefilm.etl.domain.model.ref.SeasonTranslationRow;
import com.sitefilm.etl.domain.port.repository.SeriesDetailsRepositoryPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class SeriesDetailsFallbackService {

    private final SeriesDetailsRepositoryPort repository;
    private final MissingTranslationProcessor missingTranslationProcessor;

    public SeriesDetailsFallbackService(SeriesDetailsRepositoryPort repository,
                                        MissingTranslationProcessor missingTranslationProcessor) {
        this.repository = repository;
        this.missingTranslationProcessor = missingTranslationProcessor;
    }

    @Transactional(propagation = Propagation.NESTED)
    public void persistSeriesDetails(SeriesDetails seriesDetails, Long contentId) {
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
                log.warn("Сезон #{} контента {} не удалось найти в БД; пропускаем вместе с эпизодами и переводами",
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
                    log.warn("Эпизод {} (externalId={}) контента {} не удалось найти в БД; пропускаем переводы",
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