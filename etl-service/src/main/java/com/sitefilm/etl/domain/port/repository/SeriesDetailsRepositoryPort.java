package com.sitefilm.etl.domain.port.repository;

import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import com.sitefilm.etl.domain.model.content.Episode;
import com.sitefilm.etl.domain.model.content.Season;
import com.sitefilm.etl.domain.model.content.SeriesDetails;

import java.util.List;

/**
 * Thin CRUD port for series-related persistence. All orchestration logic
 * (find-or-insert, building id-maps, wiring translations) lives in the
 * service layer, not here.
 */
public interface SeriesDetailsRepositoryPort {

    void saveSeriesHeader(SeriesDetails details, Long contentId, short seriesStatusId);

    Long findSeasonId(Long contentId, short seasonNumber);

    Long insertSeason(Season season, Long contentId);

    Long findEpisodeId(Long seasonId, Integer episodeNumber);

    Long insertEpisode(Episode episode, Long seasonId);

    void saveSeasonTranslations(Long seasonId, List<DataContentTranslation> translations);

    void saveEpisodeTranslations(Long episodeId, List<DataContentTranslation> translations);
}