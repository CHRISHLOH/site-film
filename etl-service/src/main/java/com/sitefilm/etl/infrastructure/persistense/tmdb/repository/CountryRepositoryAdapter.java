package com.sitefilm.etl.infrastructure.persistense.tmdb.repository;

import com.sitefilm.etl.configuration.convert.JsonbMapper;
import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.dictionaries.Country;
import com.sitefilm.etl.domain.model.enums.DictionaryType;
import com.sitefilm.etl.domain.port.repository.CountryRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class CountryRepositoryAdapter implements CountryRepositoryPort {

    private static final String SELECT_MAPPED = """
            SELECT c.id, c.iso_3166_1, c.translations
            FROM content_service.countries c
            JOIN content_service.dictionary_external_mappings m
                ON m.canonical_id = c.id AND m.entity_type = ? AND m.source = ?
                AND m.external_key = c.iso_3166_1
            """;

    private final JdbcTemplate jdbcTemplate;
    private final JsonbMapper jsonbMapper;

    public CountryRepositoryAdapter(JdbcTemplate jdbcTemplate, JsonbMapper jsonbMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.jsonbMapper = jsonbMapper;
    }

    @Override
    public List<Country> findAllMapped() {
        return jdbcTemplate.query(
                SELECT_MAPPED,
                (rs, _) -> new Country(
                        rs.getShort("id"),
                        rs.getString("iso_3166_1"),
                        jsonbMapper.readTranslations(rs.getString("translations"))
                ),
                DictionaryType.COUNTRY.getValue(),
                Source.TMDB.getId()
        );
    }
}
