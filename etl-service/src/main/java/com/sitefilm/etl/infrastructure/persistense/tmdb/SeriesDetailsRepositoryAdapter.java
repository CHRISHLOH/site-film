package com.sitefilm.etl.infrastructure.persistense.tmdb;

import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import com.sitefilm.etl.domain.model.content.Episode;
import com.sitefilm.etl.domain.model.content.Season;
import com.sitefilm.etl.domain.model.content.SeriesDetails;
import com.sitefilm.etl.domain.port.repository.SeriesDetailsRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;

@Repository
public class SeriesDetailsRepositoryAdapter implements SeriesDetailsRepositoryPort {
    private final JdbcTemplate jdbcTemplate;
    private final NamedParameterJdbcTemplate namedJdbc;

    public SeriesDetailsRepositoryAdapter(JdbcTemplate jdbcTemplate, NamedParameterJdbcTemplate namedJdbc) {
        this.jdbcTemplate = jdbcTemplate;
        this.namedJdbc = namedJdbc;
    }

    @Override
    public void saveSeriesHeader(SeriesDetails details, Long contentId, short seriesStatusId) {
        String sql = """
                INSERT INTO content_service.series_details
                (content_id, first_air_date, total_seasons, total_episodes, end_date, series_status)
                VALUES (?, ?, ?, ?, ?, ?)
                ON CONFLICT (content_id) DO UPDATE SET
                    first_air_date = COALESCE(EXCLUDED.first_air_date, series_details.first_air_date),
                    total_seasons = COALESCE(EXCLUDED.total_seasons, series_details.total_seasons),
                    total_episodes = COALESCE(EXCLUDED.total_episodes, series_details.total_episodes),
                    end_date = COALESCE(EXCLUDED.end_date, series_details.end_date),
                    series_status = COALESCE(EXCLUDED.series_status, series_details.series_status)
                """;
        jdbcTemplate.update(
                sql,
                contentId,
                details.firstAirDate(),
                details.numberOfSeasons() == null ? null : details.numberOfSeasons().shortValue(),
                details.numberOfEpisodes() == null ? null : details.numberOfEpisodes().shortValue(),
                details.lastAirDate(),
                seriesStatusId
        );
    }

    @Override
    public Long findSeasonId(Long contentId, short seasonNumber) {
        List<Long> ids = namedJdbc.queryForList(
                "SELECT id FROM content_service.seasons WHERE content_id = :contentId AND season_number = :seasonNumber",
                new MapSqlParameterSource()
                        .addValue("contentId", contentId)
                        .addValue("seasonNumber", seasonNumber),
                Long.class
        );
        return ids.isEmpty() ? null : ids.get(0);
    }

    @Override
    public Long insertSeason(Season season, Long contentId) {
        String sql = """
                INSERT INTO content_service.seasons(content_id, season_number, release_date, episodes_count)
                VALUES (?, ?, ?, ?)
                ON CONFLICT (content_id, season_number) DO NOTHING
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setLong(1, contentId);
            ps.setObject(2, season.seasonNumber() == null ? null : season.seasonNumber().shortValue());
            ps.setObject(3, season.airDate() == null ? null : java.sql.Date.valueOf(season.airDate()));
            ps.setObject(4, season.episodeCount() == null ? null : season.episodeCount().shortValue());
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        return key != null ? key.longValue() : null;
    }

    @Override
    public Long findEpisodeId(Long seasonId, Integer episodeNumber) {
        List<Long> ids = namedJdbc.queryForList(
                "SELECT id FROM content_service.episodes WHERE season_id = :seasonId AND episode_number = :episodeNumber",
                new MapSqlParameterSource()
                        .addValue("seasonId", seasonId)
                        .addValue("episodeNumber", episodeNumber),
                Long.class
        );
        return ids.isEmpty() ? null : ids.getFirst();
    }

    @Override
    public Long insertEpisode(Episode episode, Long seasonId) {
        String sql = """
                INSERT INTO content_service.episodes(season_id, episode_number, duration_minutes, air_date)
                VALUES (?, ?, ?, ?)
                ON CONFLICT (season_id, episode_number) DO NOTHING
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setLong(1, seasonId);
            ps.setObject(2, episode.episodeNumber());
            ps.setObject(3, episode.runtime());
            ps.setObject(4, episode.airDate() == null ? null : java.sql.Date.valueOf(episode.airDate()));
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        return key != null ? key.longValue() : null;
    }

    @Override
    public void saveSeasonTranslations(Long seasonId, List<DataContentTranslation> translations) {
        if (translations == null || translations.isEmpty()) return;
        String sql = """
                INSERT INTO content_service.season_translations(season_id, locale, title, description)
                VALUES (?, ?, ?, ?)
                ON CONFLICT (season_id, locale) DO NOTHING
                """;
        jdbcTemplate.batchUpdate(
                sql,
                translations,
                translations.size(),
                (ps, t) -> {
                    ps.setLong(1, seasonId);
                    ps.setString(2, t.locale());
                    ps.setString(3, t.title());
                    ps.setString(4, t.description());
                }
        );
    }

    @Override
    public void saveEpisodeTranslations(Long episodeId, List<DataContentTranslation> translations) {
        if (translations == null || translations.isEmpty()) return;
        String sql = """
                INSERT INTO content_service.episode_translations(episode_id, locale, title, description, plot_summary)
                VALUES (?, ?, ?, ?, ?)
                ON CONFLICT (episode_id, locale) DO NOTHING
                """;
        jdbcTemplate.batchUpdate(
                sql,
                translations,
                translations.size(),
                (ps, t) -> {
                    ps.setLong(1, episodeId);
                    ps.setString(2, t.locale());
                    ps.setString(3, t.title());
                    ps.setString(4, t.description());
                    ps.setString(5, t.plotSummary());
                }
        );
    }
}