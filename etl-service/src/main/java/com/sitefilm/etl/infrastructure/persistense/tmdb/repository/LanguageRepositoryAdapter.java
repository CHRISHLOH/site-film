package com.sitefilm.etl.infrastructure.persistense.tmdb.repository;

import com.sitefilm.etl.configuration.convert.JsonbMapper;
import com.sitefilm.etl.domain.model.dictionaries.Language;
import com.sitefilm.etl.domain.port.repository.LanguageRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;

@Repository
public class LanguageRepositoryAdapter extends AbstractDictionaryRepository<Language> implements LanguageRepositoryPort {
    private static final String UPSERT = """
        INSERT INTO content_service.languages(iso_639_1, translations)
        VALUES (?, ?::jsonb)
        ON CONFLICT (iso_639_1) DO UPDATE
        SET translations = excluded.translations
        """;

    private static final String UPSERT_RETURNING = UPSERT + " RETURNING id, iso_639_1, translations";

    private static final String SELECT_ALL = "SELECT * FROM content_service.languages";

    public LanguageRepositoryAdapter(JdbcTemplate jdbcTemplate, JsonbMapper jsonbMapper) {
        super(jdbcTemplate, jsonbMapper);
    }

    @Override
    protected String upsertSql() { return UPSERT; }

    @Override
    protected String upsertReturningSql() { return UPSERT_RETURNING; }

    @Override
    protected String selectAllSql() { return SELECT_ALL; }

    @Override
    protected RowMapper<Language> rowMapper() {
        return (rs, rowNum) -> new Language(
                rs.getShort("id"),
                rs.getString("iso_639_1"),
                jsonbMapper.readTranslations(rs.getString("translations"))
        );
    }

    @Override
    protected void bindBatchParams(PreparedStatement ps, Language language) throws SQLException {
        ps.setString(1, language.getIso_639_1());
        ps.setObject(2, jsonbMapper.toJson(language.getTranslations()), Types.OTHER);
    }

    @Override
    protected Object[] singleArgs(Language language) {
        return new Object[]{language.getIso_639_1(), jsonbMapper.toJson(language.getTranslations())};
    }
}