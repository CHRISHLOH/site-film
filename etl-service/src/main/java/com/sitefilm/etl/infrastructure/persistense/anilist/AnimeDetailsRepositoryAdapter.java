package com.sitefilm.etl.infrastructure.persistense.anilist;

import com.sitefilm.etl.domain.model.content.AnimeDetails;
import com.sitefilm.etl.domain.port.repository.AnimeDetailsRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.Types;

@Repository
public class AnimeDetailsRepositoryAdapter implements AnimeDetailsRepositoryPort {
    private static final String UPSERT = """
            INSERT INTO content_service.anime_details(
                content_id, episodes, duration, season, season_year, format, source,
                trailer_id, trailer_site, start_date, end_date, average_score, popularity
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT (content_id) DO UPDATE SET
                episodes = COALESCE(EXCLUDED.episodes, anime_details.episodes),
                duration = COALESCE(EXCLUDED.duration, anime_details.duration),
                season = COALESCE(EXCLUDED.season, anime_details.season),
                season_year = COALESCE(EXCLUDED.season_year, anime_details.season_year),
                format = COALESCE(EXCLUDED.format, anime_details.format),
                source = COALESCE(EXCLUDED.source, anime_details.source),
                trailer_id = COALESCE(EXCLUDED.trailer_id, anime_details.trailer_id),
                trailer_site = COALESCE(EXCLUDED.trailer_site, anime_details.trailer_site),
                start_date = COALESCE(EXCLUDED.start_date, anime_details.start_date),
                end_date = COALESCE(EXCLUDED.end_date, anime_details.end_date),
                average_score = COALESCE(EXCLUDED.average_score, anime_details.average_score),
                popularity = COALESCE(EXCLUDED.popularity, anime_details.popularity)
            """;

    private final JdbcTemplate jdbcTemplate;

    public AnimeDetailsRepositoryAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void saveDetails(AnimeDetails d, Long contentId) {
        jdbcTemplate.update(
                UPSERT,
                ps -> {
                    ps.setLong(1, contentId);
                    ps.setObject(2, d.episodes(), Types.SMALLINT);
                    ps.setObject(3, d.duration(), Types.SMALLINT);
                    ps.setString(4, d.season());
                    ps.setObject(5, d.seasonYear(), Types.SMALLINT);
                    ps.setString(6, d.format());
                    ps.setString(7, d.source());
                    ps.setString(8, d.trailerId());
                    ps.setString(9, d.trailerSite());
                    ps.setObject(10, d.startDate() != null ? Date.valueOf(d.startDate()) : null);
                    ps.setObject(11, d.endDate() != null ? Date.valueOf(d.endDate()) : null);
                    ps.setObject(12, d.averageScore(), Types.SMALLINT);
                    ps.setObject(13, d.popularity(), Types.INTEGER);
                }
        );
    }
}
