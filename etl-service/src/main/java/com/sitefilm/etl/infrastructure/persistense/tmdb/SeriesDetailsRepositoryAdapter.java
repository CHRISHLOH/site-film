package com.sitefilm.etl.infrastructure.persistense.tmdb;

import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.content.Season;
import com.sitefilm.etl.domain.model.content.SeriesDetails;
import com.sitefilm.etl.domain.model.enums.ExternalRefEntityType;
import com.sitefilm.etl.domain.model.enums.ExternalRefKind;
import com.sitefilm.etl.domain.model.ref.EpisodeInsertRow;
import com.sitefilm.etl.domain.model.ref.EpisodeTranslationRow;
import com.sitefilm.etl.domain.model.ref.ExternalRefRow;
import com.sitefilm.etl.domain.model.ref.SeasonTranslationRow;
import com.sitefilm.etl.domain.port.repository.ExternalRefRepositoryPort;
import com.sitefilm.etl.domain.port.repository.SeriesDetailsRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Repository
public class SeriesDetailsRepositoryAdapter implements SeriesDetailsRepositoryPort {
    private final JdbcTemplate jdbcTemplate;
    private final NamedParameterJdbcTemplate namedJdbc;
    private final ExternalRefRepositoryPort externalRefRepository;

    public SeriesDetailsRepositoryAdapter(JdbcTemplate jdbcTemplate,
                                          NamedParameterJdbcTemplate namedJdbc,
                                          ExternalRefRepositoryPort externalRefRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.namedJdbc = namedJdbc;
        this.externalRefRepository = externalRefRepository;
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
                details.seriesStatusId(),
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
                    ps.setObject(4, season.airDate() == null ? null : java.sql.Date.valueOf(season.airDate()));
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
                INSERT INTO content_service.episodes(season_id, episode_number, duration_minutes, air_date, episode_type)
                VALUES (?, ?, ?, ?, ?)
                ON CONFLICT (season_id, episode_number) DO UPDATE SET
                    duration_minutes = COALESCE(EXCLUDED.duration_minutes, episodes.duration_minutes),
                    air_date = COALESCE(EXCLUDED.air_date, episodes.air_date),
                    episode_type = COALESCE(EXCLUDED.episode_type, episodes.episode_type),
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
                    ps.setObject(4, row.airDate() == null ? null : java.sql.Date.valueOf(row.airDate()));
                    ps.setString(5, row.episodeType());
                }
        );
        saveEpisodeExternalRefs(rows);
    }

    private void saveEpisodeExternalRefs(List<EpisodeInsertRow> rows) {
        List<EpisodeInsertRow> withExternalId = rows.stream()
                .filter(r -> r.externalId() != null)
                .toList();
        if (withExternalId.isEmpty()) return;

        Map<String, Long> idsByKey = new HashMap<>();
        int chunkSize = 1000;
        for (int i = 0; i < withExternalId.size(); i += chunkSize) {
            List<EpisodeInsertRow> chunk = withExternalId.subList(i, Math.min(i + chunkSize, withExternalId.size()));
            List<Object[]> pairs = chunk.stream()
                    .map(r -> new Object[]{r.seasonId(), r.episodeNumber()})
                    .toList();
            namedJdbc.query(
                    """
                    SELECT id, season_id, episode_number FROM content_service.episodes
                    WHERE (season_id, episode_number) IN (:pairs)
                    """,
                    new MapSqlParameterSource("pairs", pairs),
                    rs -> {
                        idsByKey.put(rs.getLong("season_id") + ":" + rs.getInt("episode_number"), rs.getLong("id"));
                    }
            );
        }

        List<ExternalRefRow> refs = withExternalId.stream()
                .map(r -> {
                    Long episodeId = idsByKey.get(r.seasonId() + ":" + r.episodeNumber());
                    if (episodeId == null) return null;
                    return new ExternalRefRow(
                            Source.TMDB.getId(),
                            ExternalRefKind.TMDB_EPISODE.getValue(),
                            r.externalId(),
                            ExternalRefEntityType.EPISODE.getValue(),
                            episodeId
                    );
                })
                .filter(Objects::nonNull)
                .toList();
        externalRefRepository.saveRefs(refs);
    }

    @Override
    public Map<Long, Long> findEpisodeIdsByExternalId(Long contentId) {
        String sql = """
                SELECT r.external_id, r.entity_id AS id
                FROM content_service.external_ref r
                JOIN content_service.episodes e ON e.id = r.entity_id
                JOIN content_service.seasons s ON s.id = e.season_id
                WHERE s.content_id = :contentId AND r.source = :source AND r.kind = :kind
                """;
        return namedJdbc.query(
                sql,
                new MapSqlParameterSource()
                        .addValue("contentId", contentId)
                        .addValue("source", Source.TMDB.getId())
                        .addValue("kind", ExternalRefKind.TMDB_EPISODE.getValue()),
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
