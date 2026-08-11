package com.sitefilm.etl.infrastructure.persistense.tmdb;

import com.sitefilm.etl.domain.model.person.Person;
import com.sitefilm.etl.domain.port.repository.PersonRepositoryPort;
import com.sitefilm.etl.domain.model.person.PersonIds;
import com.sitefilm.etl.domain.model.person.PersonTranslationRow;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.util.Collections;
import java.util.List;

@Repository
public class PersonRepositoryAdapter implements PersonRepositoryPort {
    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;
    private final JdbcTemplate jdbcTemplate;

    public PersonRepositoryAdapter(
            NamedParameterJdbcTemplate namedParameterJdbcTemplate,
            JdbcTemplate jdbcTemplate
    ) {
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
        this.jdbcTemplate = jdbcTemplate;
    }

    public void savePersons(List<Person> persons) {
        String sql = """
                INSERT INTO content_service.persons(
                    original_name, birth_date, death_date, gender,
                    birth_place, known_as, photo_url, external_id, source
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (external_id, source) DO NOTHING
                """;
        jdbcTemplate.batchUpdate(
                sql,
                persons,
                200,
                (ps, person) -> {
                    ps.setString(1, person.getName());
                    ps.setObject(2, person.getBirthDate() != null
                            ? Date.valueOf(person.getBirthDate()) : null);
                    ps.setObject(3, person.getDeathDate() != null
                            ? Date.valueOf(person.getDeathDate()) : null);
                    ps.setInt(4, person.getGender().getGenderId());
                    ps.setString(5, person.getBirthPlace());
                    ps.setInt(6, person.getKnownAs() != null
                            ? person.getKnownAs().getId() : 1);
                    ps.setString(7, person.getPhotoUrl());
                    ps.setLong(8, person.getExternalId());
                    ps.setInt(9, person.getSource().getId());
                }
        );
    }

    public void saveTranslation(List<PersonTranslationRow> translations) {
        jdbcTemplate.batchUpdate(
                """
                INSERT INTO content_service.person_translations(person_id, locale, locale_name, biography)
                VALUES (?, ?, ?, ?)
                ON CONFLICT DO NOTHING
                """,
                translations,
                translations.size(),
                (ps, t) -> {
                    ps.setLong(1, t.personId());
                    ps.setString(2, t.locale());
                    ps.setString(3, t.localeName());
                    ps.setString(4, t.biography());
                }
        );
    }

    public List<PersonIds> getPersonsWithId(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        String sql = """
                SELECT id, external_id
                FROM content_service.persons
                WHERE external_id IN (:externalIds)
                """;
        List<PersonIds> result = new java.util.ArrayList<>();
        int chunkSize = 1000;
        for (int i = 0; i < ids.size(); i += chunkSize) {
            List<Long> chunk = ids.subList(i, Math.min(i + chunkSize, ids.size()));
            result.addAll(namedParameterJdbcTemplate.query(
                    sql,
                    new MapSqlParameterSource("externalIds", chunk),
                    (rs, rowNum) -> new PersonIds(
                            rs.getLong("id"),
                            rs.getLong("external_id")
                    )
            ));
        }
        return result;
    }

    public void  saveOnePerson(Person person) {
        String sql = """
                INSERT INTO content_service.persons(
                    original_name, birth_date, death_date, gender,
                    birth_place, known_as, photo_url, external_id, source
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (external_id, source) DO NOTHING
                """;
        jdbcTemplate.update(
                sql,
                ps -> {
                    ps.setString(1, person.getName());
                    ps.setObject(2, person.getBirthDate() != null
                            ? Date.valueOf(person.getBirthDate()) : null);
                    ps.setObject(3, person.getDeathDate() != null
                            ? Date.valueOf(person.getDeathDate()) : null);
                    ps.setInt(4, person.getGender().getGenderId());
                    ps.setString(5, person.getBirthPlace());
                    ps.setInt(6, person.getKnownAs() != null
                            ? person.getKnownAs().getId() : 1);
                    ps.setString(7, person.getPhotoUrl());
                    ps.setLong(8, person.getExternalId());
                    ps.setInt(9, person.getSource().getId());
                }
        );
    }

    public void saveOnePersonTranslation(PersonTranslationRow t) {
        jdbcTemplate.update(
                """
                INSERT INTO content_service.person_translations(person_id, locale, locale_name, biography)
                VALUES (?, ?, ?, ?)
                ON CONFLICT DO NOTHING
                """,
                ps -> {
                    ps.setLong(1, t.personId());
                    ps.setString(2, t.locale());
                    ps.setString(3, t.localeName());
                    ps.setString(4, t.biography());
                }
        );
    }
}

