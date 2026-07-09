package com.sitefilm.etl.infrastructure.persistense.tmdb.repository;

import com.sitefilm.etl.configuration.convert.JsonbMapper;
import com.sitefilm.etl.domain.model.dictionaries.Genre;
import com.sitefilm.etl.domain.port.repository.GenreRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;

@Repository
public class GenreRepositoryAdapter extends AbstractDictionaryRepository<Genre> implements GenreRepositoryPort {
    private static final String UPSERT = """
        INSERT INTO content_service.genres(external_id, translations)
        VALUES (?, ?::jsonb)
        ON CONFLICT (external_id) DO UPDATE
        SET translations = excluded.translations
        """;

    private static final String UPSERT_RETURNING = UPSERT + " RETURNING id, external_id, translations";

    private static final String SELECT_ALL = "SELECT * FROM content_service.genres";

    public GenreRepositoryAdapter(JdbcTemplate jdbcTemplate, JsonbMapper jsonbMapper) {
        super(jdbcTemplate, jsonbMapper);
    }

    @Override
    protected String upsertSql() { return UPSERT; }

    @Override
    protected String upsertReturningSql() { return UPSERT_RETURNING; }

    @Override
    protected String selectAllSql() { return SELECT_ALL; }

    @Override
    protected RowMapper<Genre> rowMapper() {
        return (rs, rowNum) -> new Genre(
                rs.getShort("id"),
                rs.getInt("external_id"),
                jsonbMapper.readTranslations(rs.getString("translations"))
        );
    }

    @Override
    protected void bindBatchParams(PreparedStatement ps, Genre genre) throws SQLException {
        ps.setLong(1, genre.getExternalId());
        ps.setObject(2, jsonbMapper.toJson(genre.getTranslations()), Types.OTHER);
    }

    @Override
    protected Object[] singleArgs(Genre genre) {
        return new Object[]{genre.getExternalId(), jsonbMapper.toJson(genre.getTranslations())};
    }
}