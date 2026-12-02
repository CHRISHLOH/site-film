package com.sitefilm.etl.infrastructure.persistense.tmdb.repository;

import com.sitefilm.etl.configuration.convert.JsonbMapper;
import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.dictionaries.Career;
import com.sitefilm.etl.domain.model.enums.DictionaryType;
import com.sitefilm.etl.domain.model.person.CareerType;
import com.sitefilm.etl.domain.port.repository.CareerRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class CareerRepositoryAdapter implements CareerRepositoryPort {

    private static final String SELECT_MAPPED = """
            SELECT c.id, c.type, c.translations
            FROM content_service.careers c
            JOIN content_service.dictionary_external_mappings m
                ON m.canonical_id = c.id AND m.entity_type = ? AND m.source = ?
            """;

    private final JdbcTemplate jdbcTemplate;
    private final JsonbMapper jsonbMapper;

    public CareerRepositoryAdapter(JdbcTemplate jdbcTemplate, JsonbMapper jsonbMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.jsonbMapper = jsonbMapper;
    }

    @Override
    public List<Career> findAllMapped() {
        return jdbcTemplate.query(
                SELECT_MAPPED,
                (rs, _) -> new Career(
                        rs.getShort("id"),
                        CareerType.fromId(rs.getShort("type")),
                        jsonbMapper.readTranslations(rs.getString("translations"))
                ),
                DictionaryType.CAREER.getValue(),
                Source.TMDB.getId()
        );
    }
}
