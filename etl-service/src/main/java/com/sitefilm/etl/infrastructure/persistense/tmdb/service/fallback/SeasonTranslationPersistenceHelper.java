package com.sitefilm.etl.infrastructure.persistense.tmdb.service.fallback;

import com.sitefilm.etl.application.collector.MissingTranslationProcessor;
import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import com.sitefilm.etl.domain.model.content.Season;
import com.sitefilm.etl.domain.model.ref.SeasonTranslationRow;
import com.sitefilm.etl.domain.model.translations.TranslationProcess;
import com.sitefilm.etl.domain.port.repository.SeriesDetailsRepositoryPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class SeasonTranslationPersistenceHelper {

    private final SeriesDetailsRepositoryPort repository;
    private final MissingTranslationProcessor missingTranslationProcessor;

    public SeasonTranslationPersistenceHelper(SeriesDetailsRepositoryPort repository,
                                             MissingTranslationProcessor missingTranslationProcessor) {
        this.repository = repository;
        this.missingTranslationProcessor = missingTranslationProcessor;
    }

    public void saveTranslations(List<Season> validSeasons, Map<Short, Long> seasonIdsByNumber, Long contentId) {
        List<SeasonTranslationRow> seasonTranslationRows = new ArrayList<>();
        List<TranslationProcess> missingTranslations = new ArrayList<>();
        for (Season season : validSeasons) {
            Long seasonId = seasonIdsByNumber.get(season.seasonNumber().shortValue());
            if (seasonId == null) {
                log.warn("Сезон #{} контента {} не удалось найти в БД; пропускаем переводы",
                        season.seasonNumber(), contentId);
                continue;
            }
            if (season.translations() != null) {
                for (DataContentTranslation t : season.translations()) {
                    seasonTranslationRows.add(SeasonTranslationRow.of(seasonId, t));
                }
                missingTranslations.addAll(missingTranslationProcessor.collectMissingSeasonTranslations(season.translations(), seasonId));
            }
        }
        repository.saveSeasonTranslations(seasonTranslationRows);
        missingTranslationProcessor.saveProcesses(missingTranslations);
    }
}