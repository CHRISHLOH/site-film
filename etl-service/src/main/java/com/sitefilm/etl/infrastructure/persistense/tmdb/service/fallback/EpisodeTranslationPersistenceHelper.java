package com.sitefilm.etl.infrastructure.persistense.tmdb.service.fallback;

import com.sitefilm.etl.application.collector.MissingTranslationProcessor;
import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import com.sitefilm.etl.domain.model.content.Episode;
import com.sitefilm.etl.domain.model.content.Season;
import com.sitefilm.etl.domain.model.ref.EpisodeTranslationRow;
import com.sitefilm.etl.domain.model.translations.TranslationProcess;
import com.sitefilm.etl.domain.port.repository.SeriesDetailsRepositoryPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class EpisodeTranslationPersistenceHelper {

    private final SeriesDetailsRepositoryPort repository;
    private final MissingTranslationProcessor missingTranslationProcessor;

    public EpisodeTranslationPersistenceHelper(SeriesDetailsRepositoryPort repository,
                                               MissingTranslationProcessor missingTranslationProcessor) {
        this.repository = repository;
        this.missingTranslationProcessor = missingTranslationProcessor;
    }

    public void saveTranslations(List<Season> validSeasons, Map<Long, Long> episodeDbIdsByExternalId, Long contentId) {
        if (episodeDbIdsByExternalId.isEmpty()) {
            return;
        }
        List<EpisodeTranslationRow> episodeTranslationRows = new ArrayList<>();
        List<TranslationProcess> missingTranslations = new ArrayList<>();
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
                missingTranslations.addAll(missingTranslationProcessor.collectMissingEpisodeTranslations(episode.translations(), episodeDbId));
            }
        }
        repository.saveEpisodeTranslations(episodeTranslationRows);
        missingTranslationProcessor.saveProcesses(missingTranslations);
    }
}