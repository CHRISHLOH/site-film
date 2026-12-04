package com.sitefilm.etl.infrastructure.persistense.tmdb;

import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.enums.ExternalRefEntityType;
import com.sitefilm.etl.domain.model.enums.ExternalRefKind;
import com.sitefilm.etl.domain.model.person.CareerType;
import com.sitefilm.etl.domain.model.person.Person;
import com.sitefilm.etl.domain.model.person.PersonIds;
import com.sitefilm.etl.domain.model.person.PersonTranslationRow;
import com.sitefilm.etl.domain.model.ref.ExternalRefRow;
import com.sitefilm.etl.domain.port.repository.ExternalRefRepositoryPort;
import com.sitefilm.etl.domain.port.repository.PersonRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Repository
public class PersonRepositoryAdapter implements PersonRepositoryPort {

    private static final String INSERT_PERSON = """
            INSERT INTO content_service.persons(
                original_name, birth_date, death_date, gender,
                birth_place, known_as, photo_url, source
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;
    private final JdbcTemplate jdbcTemplate;
    private final ExternalRefRepositoryPort externalRefRepository;

    public PersonRepositoryAdapter(
            NamedParameterJdbcTemplate namedParameterJdbcTemplate,
            JdbcTemplate jdbcTemplate,
            ExternalRefRepositoryPort externalRefRepository
    ) {
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
        this.jdbcTemplate = jdbcTemplate;
        this.externalRefRepository = externalRefRepository;
    }

    public void savePersons(List<Person> persons) {
        if (persons == null || persons.isEmpty()) return;

        List<Long> ids = jdbcTemplate.execute((Connection con) -> {
            PreparedStatement ps = con.prepareStatement(INSERT_PERSON, new String[]{"id"});
            for (Person person : persons) {
                bindPerson(ps, person);
                ps.addBatch();
            }
            ps.executeBatch();
            ResultSet rs = ps.getGeneratedKeys();
            List<Long> generated = new ArrayList<>(persons.size());
            while (rs.next()) {
                generated.add(rs.getLong("id"));
            }
            return generated;
        });
        if (ids == null || ids.size() != persons.size()) {
            throw new IllegalStateException(
                    "Persons batch returned " + (ids == null ? 0 : ids.size()) + " ids for " + persons.size() + " rows");
        }

        List<ExternalRefRow> refs = new ArrayList<>(persons.size());
        for (int i = 0; i < persons.size(); i++) {
            Person person = persons.get(i);
            refs.add(new ExternalRefRow(
                    person.getSource().getId(),
                    personKind(person).getValue(),
                    person.getExternalId(),
                    ExternalRefEntityType.PERSON.getValue(),
                    ids.get(i)
            ));
        }
        externalRefRepository.saveRefs(refs);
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
                SELECT external_id, entity_id AS id
                FROM content_service.external_ref
                WHERE source = :source AND kind = :kind AND external_id IN (:externalIds)
                """;
        List<PersonIds> result = new ArrayList<>();
        int chunkSize = 1000;
        for (int i = 0; i < ids.size(); i += chunkSize) {
            List<Long> chunk = ids.subList(i, Math.min(i + chunkSize, ids.size()));
            result.addAll(namedParameterJdbcTemplate.query(
                    sql,
                    new MapSqlParameterSource()
                            .addValue("source", Source.TMDB.getId())
                            .addValue("kind", ExternalRefKind.TMDB_PERSON.getValue())
                            .addValue("externalIds", chunk),
                    (rs, _) -> new PersonIds(
                            rs.getLong("id"),
                            rs.getLong("external_id")
                    )
            ));
        }
        return result;
    }

    public void saveOnePerson(Person person) {
        ExternalRefKind kind = personKind(person);
        Long existingId = externalRefRepository.findEntityId(person.getSource(), kind, person.getExternalId());
        if (existingId != null) {
            return;
        }
        Long id = jdbcTemplate.queryForObject(
                INSERT_PERSON + " RETURNING id",
                (rs, _) -> rs.getLong("id"),
                personArgs(person)
        );
        externalRefRepository.saveRef(person.getSource(), kind, person.getExternalId(), ExternalRefEntityType.PERSON, id);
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

    private static ExternalRefKind personKind(Person person) {
        return person.getSource() == Source.ANILIST
                ? ExternalRefKind.ANILIST_STAFF
                : ExternalRefKind.TMDB_PERSON;
    }

    private static void bindPerson(PreparedStatement ps, Person person) throws SQLException {
        ps.setString(1, person.getName());
        ps.setObject(2, person.getBirthDate() != null ? Date.valueOf(person.getBirthDate()) : null);
        ps.setObject(3, person.getDeathDate() != null ? Date.valueOf(person.getDeathDate()) : null);
        ps.setInt(4, person.getGender().getGenderId());
        ps.setString(5, person.getBirthPlace());
        ps.setInt(6, person.getKnownAs() != null ? person.getKnownAs().getId() : CareerType.UNKNOWN.getId());
        ps.setString(7, person.getPhotoUrl());
        ps.setInt(8, person.getSource().getId());
    }

    private static Object[] personArgs(Person person) {
        return new Object[]{
                person.getName(),
                person.getBirthDate() != null ? Date.valueOf(person.getBirthDate()) : null,
                person.getDeathDate() != null ? Date.valueOf(person.getDeathDate()) : null,
                person.getGender().getGenderId(),
                person.getBirthPlace(),
                person.getKnownAs() != null ? person.getKnownAs().getId() : CareerType.UNKNOWN.getId(),
                person.getPhotoUrl(),
                person.getSource().getId()
        };
    }
}
