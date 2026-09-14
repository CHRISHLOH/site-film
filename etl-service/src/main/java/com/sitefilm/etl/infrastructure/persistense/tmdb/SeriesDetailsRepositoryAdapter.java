package com.sitefilm.etl.infrastructure.persistense.tmdb;

import com.sitefilm.etl.domain.model.content.Season;
import com.sitefilm.etl.domain.model.content.SeriesDetails;
import com.sitefilm.etl.domain.model.ref.EpisodeInsertRow;
import com.sitefilm.etl.domain.model.ref.EpisodeTranslationRow;
import com.sitefilm.etl.domain.model.ref.SeasonTranslationRow;
import com.sitefilm.etl.domain.port.repository.SeriesDetailsRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
public class SeriesDetailsRepositoryAdapter implements SeriesDetailsRepositoryPort {
    private final JdbcTemplate jdbcTemplate;
    private final NamedParameterJdbcTemplate namedJdbc;

    public SeriesDetailsRepositoryAdapter(JdbcTemplate jdbcTemplate, NamedParameterJdbcTemplate namedJdbc) {
        this.jdbcTemplate = jdbcTemplate;
        this.namedJdbc = namedJdbc;
    }

    @Override
    public void saveSeriesDetails(SeriesDetails details, Long contentId) {
        String sql = """
                INSERT INTO content_service.series_details
                (content_id, first_air_date, total_seasons, total_episodes, series_status, average_episode_duration, end_date, series_type)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (content_id) DO UPDATE SET
                    first_air_date = COALESCE(EXCLUDED.first_air_date, series_details.first_air_date),
                    total_seasons = COALESCE(EXCLUDED.total_seasons, series_details.total_seasons),
                    total_episodes = COALESCE(EXCLUDED.total_episodes, series_details.total_episodes),
                    series_status = COALESCE(EXCLUDED.series_status, series_details.series_status),
                    average_episode_duration = COALESCE(EXCLUDED.average_episode_duration, series_details.average_episode_duration),
                    end_date = COALESCE(EXCLUDED.end_date, series_details.end_date),
                    series_type = COALESCE(EXCLUDED.series_type, series_details.series_type)
                """;
        jdbcTemplate.update(
                sql,
                contentId,
                details.firstAirDate(),
                details.numberOfSeasons() == null ? null : details.numberOfSeasons().shortValue(),
                details.numberOfEpisodes() == null ? null : details.numberOfEpisodes().shortValue(),
                details.seriesStatus() == null ? null : details.seriesStatus().getId(),
                details.averageEpisodeDuration() == null ? null : details.averageEpisodeDuration().shortValue(),
                details.lastAirDate(),
                details.type().getId()
        );
    }

    @Override
    public void insertSeasons(List<Season> seasons, Long contentId) {
        if (seasons == null || seasons.isEmpty()) return;
        String sql = """
                INSERT INTO content_service.seasons(content_id, season_number, poster_url, release_date, episodes_count)
                VALUES (?, ?, ?, ?, ?)
                ON CONFLICT (content_id, season_number) DO UPDATE SET
                    poster_url = COALESCE(EXCLUDED.poster_url, seasons.poster_url),
                    release_date = COALESCE(EXCLUDED.release_date, seasons.release_date),
                    episodes_count = COALESCE(EXCLUDED.episodes_count, seasons.episodes_count),
                    updated_at = NOW()
                """;
        jdbcTemplate.batchUpdate(
                sql,
                seasons,
                seasons.size(),
                (ps, season) -> {
                    ps.setLong(1, contentId);
                    ps.setObject(2, season.seasonNumber() == null ? null : season.seasonNumber().shortValue());
                    ps.setString(3, season.posterUrl());
                    ps.setObject(4, season.airDate() == null ? null : Date.valueOf(season.airDate()));
                    ps.setObject(5, season.episodeCount() == null ? null : season.episodeCount().shortValue());
                }
        );
    }

    @Override
    public Map<Short, Long> findSeasonIds(Long contentId) {
        String sql = """
                SELECT id, season_number FROM content_service.seasons
                WHERE content_id = :contentId
                """;
        return namedJdbc.query(
                sql,
                new MapSqlParameterSource("contentId", contentId),
                (rs, rowNum) -> Map.entry(rs.getShort("season_number"), rs.getLong("id"))
        ).stream().collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    @Override
    public void insertEpisodes(List<EpisodeInsertRow> rows) {
        if (rows == null || rows.isEmpty()) return;
        String sql = """
                INSERT INTO content_service.episodes(season_id, episode_number, duration_minutes, air_date, episode_type, external_id)
                VALUES (?, ?, ?, ?, ?, ?)
                ON CONFLICT (season_id, episode_number) DO UPDATE SET
                    duration_minutes = COALESCE(EXCLUDED.duration_minutes, episodes.duration_minutes),
                    air_date = COALESCE(EXCLUDED.air_date, episodes.air_date),
                    episode_type = COALESCE(EXCLUDED.episode_type, episodes.episode_type),
                    external_id = COALESCE(EXCLUDED.external_id, episodes.external_id),
                    updated_at = NOW()
                """;
        jdbcTemplate.batchUpdate(
                sql,
                rows,
                rows.size(),
                (ps, row) -> {
                    ps.setLong(1, row.seasonId());
                    ps.setObject(2, row.episodeNumber());
                    ps.setObject(3, row.runtime());
                    ps.setObject(4, row.airDate() == null ? null : Date.valueOf(row.airDate()));
                    ps.setString(5, row.episodeType());
                    ps.setObject(6, row.externalId());
                }
        );
    }

    @Override
    public Map<Long, Long> findEpisodeIdsByExternalId(Long contentId) {
        String sql = """
                SELECT e.id, e.external_id
                FROM content_service.episodes e
                JOIN content_service.seasons s ON s.id = e.season_id
                WHERE s.content_id = :contentId AND e.external_id IS NOT NULL
                """;
        return namedJdbc.query(
                sql,
                new MapSqlParameterSource("contentId", contentId),
                (rs, rowNum) -> Map.entry(rs.getLong("external_id"), rs.getLong("id"))
        ).stream().collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    @Override
    public void saveSeasonTranslations(List<SeasonTranslationRow> rows) {
        if (rows == null || rows.isEmpty()) return;
        String sql = """
                INSERT INTO content_service.season_translations(season_id, locale, title, description)
                VALUES (?, ?, ?, ?)
                ON CONFLICT (season_id, locale) DO NOTHING
                """;
        jdbcTemplate.batchUpdate(
                sql,
                rows,
                rows.size(),
                (ps, row) -> {
                    ps.setLong(1, row.seasonId());
                    ps.setString(2, row.locale());
                    ps.setString(3, row.title());
                    ps.setString(4, row.description());
                }
        );
    }

    @Override
    public void saveEpisodeTranslations(List<EpisodeTranslationRow> rows) {
        if (rows == null || rows.isEmpty()) return;
        String sql = """
                INSERT INTO content_service.episode_translations(episode_id, locale, title, description, plot_summary)
                VALUES (?, ?, ?, ?, ?)
                ON CONFLICT (episode_id, locale) DO NOTHING
                """;
        jdbcTemplate.batchUpdate(
                sql,
                rows,
                rows.size(),
                (ps, row) -> {
                    ps.setLong(1, row.episodeId());
                    ps.setString(2, row.locale());
                    ps.setString(3, row.title());
                    ps.setString(4, row.description());
                    ps.setString(5, row.plotSummary());
                }
        );
    }
}
