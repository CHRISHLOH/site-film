package com.sitefilm.etl.infrastructure.persistense.tmdb.service.fallback;

import com.sitefilm.etl.domain.model.content.Season;
import com.sitefilm.etl.domain.model.ref.EpisodeInsertRow;
import com.sitefilm.etl.domain.port.repository.SeriesDetailsRepositoryPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class EpisodePersistenceHelper {

    private final SeriesDetailsRepositoryPort repository;

    public EpisodePersistenceHelper(SeriesDetailsRepositoryPort repository) {
        this.repository = repository;
    }

    public void saveEpisodes(List<Season> validSeasons, Map<Short, Long> seasonIdsByNumber, Long contentId) {
        List<EpisodeInsertRow> episodeInsertRows = new ArrayList<>();
        for (Season season : validSeasons) {
            Long seasonId = seasonIdsByNumber.get(season.seasonNumber().shortValue());
            if (seasonId == null) {
                log.warn("Сезон #{} контента {} не удалось найти в БД; пропускаем эпизоды",
                        season.seasonNumber(), contentId);
                continue;
            }
            if (season.episodes() == null) continue;
            season.episodes().stream()
                    .filter(e -> e.episodeNumber() != null)
                    .forEach(e -> episodeInsertRows.add(EpisodeInsertRow.of(seasonId, e)));
        }
        repository.insertEpisodes(episodeInsertRows);
    }

    public Map<Long, Long> findEpisodeIdsByExternalId(Long contentId) {
        return repository.findEpisodeIdsByExternalId(contentId);
    }
}