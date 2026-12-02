package com.sitefilm.etl.infrastructure.persistense.tmdb.repository;

import com.sitefilm.etl.configuration.convert.JsonbMapper;
import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.dictionaries.Language;
import com.sitefilm.etl.domain.model.enums.DictionaryType;
import com.sitefilm.etl.domain.port.repository.LanguageRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class LanguageRepositoryAdapter implements LanguageRepositoryPort {

    private static final String SELECT_MAPPED = """
            SELECT l.id, l.iso_639_1, l.translations
            FROM content_service.languages l
            JOIN content_service.dictionary_external_mappings m
                ON m.canonical_id = l.id AND m.entity_type = ? AND m.source = ?
                AND m.external_key = l.iso_639_1
            """;

    private final JdbcTemplate jdbcTemplate;
    private final JsonbMapper jsonbMapper;

    public LanguageRepositoryAdapter(JdbcTemplate jdbcTemplate, JsonbMapper jsonbMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.jsonbMapper = jsonbMapper;
    }

    @Override
    public List<Language> findAllMapped() {
        return jdbcTemplate.query(
                SELECT_MAPPED,
                (rs, _) -> new Language(
                        rs.getShort("id"),
                        rs.getString("iso_639_1"),
                        jsonbMapper.readTranslations(rs.getString("translations"))
                ),
                DictionaryType.LANGUAGE.getValue(),
                Source.TMDB.getId()
        );
    }
}
