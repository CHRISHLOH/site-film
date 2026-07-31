package com.sitefilm.etl.infrastructure.persistense.tmdb;

import com.sitefilm.etl.domain.model.ref.EpisodePerson;
import com.sitefilm.etl.domain.port.repository.EpisodePersonRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class EpisodePersonRepositoryAdapter implements EpisodePersonRepositoryPort {
    private final JdbcTemplate jdbcTemplate;

    public EpisodePersonRepositoryAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void saveEpisodePersons(List<EpisodePerson> persons) {
        String sql = """
                INSERT INTO content_service.episode_persons
                (episode_id, person_id, career_id, character_name, display_order, is_guest)
                VALUES (?, ?, ?, ?, ?, ?)
                ON CONFLICT (episode_id, person_id, career_id) DO NOTHING
                """;
        jdbcTemplate.batchUpdate(
                sql,
                persons,
                persons.size(),
                (ps, p) -> {
                    ps.setLong(1, p.episodeId());
                    ps.setLong(2, p.personId());
                    ps.setObject(3, p.jobId());
                    ps.setString(4, p.characterName());
                    ps.setObject(5, p.displayOrder());
                    ps.setBoolean(6, p.guest());
                }
        );
    }

    @Override
    public void saveOneEpisodePerson(EpisodePerson p) {
        String sql = """
                INSERT INTO content_service.episode_persons
                (episode_id, person_id, career_id, character_name, display_order, is_guest)
                VALUES (?, ?, ?, ?, ?, ?)
                ON CONFLICT (episode_id, person_id, career_id) DO NOTHING
                """;
        jdbcTemplate.update(
                sql,
                ps -> {
                    ps.setLong(1, p.episodeId());
                    ps.setLong(2, p.personId());
                    ps.setObject(3, p.jobId());
                    ps.setString(4, p.characterName());
                    ps.setObject(5, p.displayOrder());
                    ps.setBoolean(6, p.guest());
                }
        );
    }
}