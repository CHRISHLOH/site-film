package com.sitefilm.etl.infrastructure.persistense.tmdb.repository;

import com.sitefilm.etl.configuration.convert.JsonbMapper;
import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.dictionaries.Genre;
import com.sitefilm.etl.domain.port.repository.GenreRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Map;

@Repository
public class GenreRepositoryAdapter extends AbstractDictionaryRepository<Genre> implements GenreRepositoryPort {
    private static final String UPSERT = """
        INSERT INTO content_service.genres(external_id, translations)
        VALUES (?, ?::jsonb)
        ON CONFLICT (external_id, source) WHERE external_id IS NOT NULL DO UPDATE
        SET translations = excluded.translations
        """;

    private static final String UPSERT_RETURNING = UPSERT + " RETURNING id, external_id, translations";

    private static final String SELECT_ALL = "SELECT * FROM content_service.genres";

    private static final String UPSERT_BY_NAME = """
        INSERT INTO content_service.genres(external_id, source, translations)
        VALUES (NULL, ?, ?::jsonb)
        ON CONFLICT ((translations->>'en-US'), source) WHERE external_id IS NULL DO UPDATE
        SET translations = excluded.translations
        RETURNING id, external_id, translations
        """;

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
        return (rs, _) -> new Genre(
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

    @Override
    public Genre saveByName(String name, Source source) {
        return jdbcTemplate.queryForObject(
                UPSERT_BY_NAME,
                rowMapper(),
                source.getId(),
                jsonbMapper.toJson(Map.of("en-US", name))
        );
    }
}
