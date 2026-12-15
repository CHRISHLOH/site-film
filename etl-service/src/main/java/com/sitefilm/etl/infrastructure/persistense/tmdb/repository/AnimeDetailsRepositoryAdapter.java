package com.sitefilm.etl.infrastructure.persistense.tmdb.repository;

import com.sitefilm.etl.domain.model.content.AnimeDetails;
import com.sitefilm.etl.domain.port.repository.AnimeDetailsRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AnimeDetailsRepositoryAdapter implements AnimeDetailsRepositoryPort {

    private final JdbcTemplate jdbcTemplate;

    public AnimeDetailsRepositoryAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void saveAnimeDetails(AnimeDetails details, Long contentId) {
        String sql = """
                INSERT INTO content_service.anime_details(content_id, release_season, season_year)
                VALUES (?, ?, ?)
                ON CONFLICT (content_id) DO UPDATE SET
                    release_season = COALESCE(EXCLUDED.release_season, anime_details.release_season),
                    season_year = COALESCE(EXCLUDED.season_year, anime_details.season_year),
                    updated_at = NOW()
                """;
        jdbcTemplate.update(
                sql,
                contentId,
                details.releaseSeason(),
                details.seasonYear()
        );
    }
}
