package com.sitefilm.etl.infrastructure.persistense.tmdb.repository;

import com.sitefilm.etl.configuration.convert.JsonbMapper;
import com.sitefilm.etl.domain.model.dictionaries.Genre;
import com.sitefilm.etl.domain.model.enums.DictionaryType;
import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.port.repository.GenreRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class GenreRepositoryAdapter implements GenreRepositoryPort {

    private static final String SELECT_MAPPED = """
            SELECT g.id, m.external_key::int AS external_id, g.translations
            FROM content_service.genres g
            JOIN content_service.dictionary_external_mappings m
                ON m.canonical_id = g.id AND m.entity_type = ? AND m.source = ?
            """;

    private final JdbcTemplate jdbcTemplate;
    private final JsonbMapper jsonbMapper;

    public GenreRepositoryAdapter(JdbcTemplate jdbcTemplate, JsonbMapper jsonbMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.jsonbMapper = jsonbMapper;
    }

    @Override
    public List<Genre> findAllMapped() {
        return jdbcTemplate.query(
                SELECT_MAPPED,
                (rs, _) -> new Genre(
                        rs.getShort("id"),
                        rs.getInt("external_id"),
                        jsonbMapper.readTranslations(rs.getString("translations"))
                ),
                DictionaryType.GENRE.getValue(),
                Source.TMDB.getId()
        );
    }
}
