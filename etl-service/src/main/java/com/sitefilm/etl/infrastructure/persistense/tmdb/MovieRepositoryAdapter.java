package com.sitefilm.etl.infrastructure.persistense.tmdb;

import com.sitefilm.etl.domain.model.content.MovieDetails;
import com.sitefilm.etl.domain.port.repository.MovieDetailsRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class MovieRepositoryAdapter implements MovieDetailsRepositoryPort {

    private final JdbcTemplate jdbcTemplate;

    public MovieRepositoryAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void saveDetails(MovieDetails details, Long contentId) {
        String sql = """
                INSERT INTO content_service.movie_details(content_id, budget, box_office, duration, release_date)
                VALUES (?, ?, ?, ?, ?)
                ON CONFLICT (content_id) DO UPDATE SET
                    budget = COALESCE(EXCLUDED.budget, movie_details.budget),
                    box_office = COALESCE(EXCLUDED.box_office, movie_details.box_office),
                    duration = COALESCE(EXCLUDED.duration, movie_details.duration),
                    release_date = COALESCE(EXCLUDED.release_date, movie_details.release_date)
                """;
        jdbcTemplate.update(
                sql,
                contentId,
                details.budget(),
                details.boxOffice(),
                details.duration(),
                details.releaseDate()
        );
    }
}
