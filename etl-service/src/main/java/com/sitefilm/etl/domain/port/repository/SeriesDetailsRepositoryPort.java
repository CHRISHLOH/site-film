package com.sitefilm.etl.domain.port.repository;

import com.sitefilm.etl.domain.model.content.Season;
import com.sitefilm.etl.domain.model.content.SeriesDetails;
import com.sitefilm.etl.domain.model.ref.EpisodeInsertRow;
import com.sitefilm.etl.domain.model.ref.EpisodeTranslationRow;
import com.sitefilm.etl.domain.model.ref.SeasonTranslationRow;

import java.util.List;
import java.util.Map;

public interface SeriesDetailsRepositoryPort {

    void saveSeriesDetails(SeriesDetails details, Long contentId);

    void insertSeasons(List<Season> seasons, Long contentId);

    Map<Short, Long> findSeasonIds(Long contentId);

    void insertEpisodes(List<EpisodeInsertRow> rows);

    Map<Long, Long> findEpisodeIdsByExternalId(Long contentId);

    void saveSeasonTranslations(List<SeasonTranslationRow> rows);

    void saveEpisodeTranslations(List<EpisodeTranslationRow> rows);
}