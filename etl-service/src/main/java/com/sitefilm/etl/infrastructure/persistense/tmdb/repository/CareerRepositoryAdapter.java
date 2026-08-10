package com.sitefilm.etl.infrastructure.persistense.tmdb.repository;

import com.sitefilm.etl.configuration.convert.JsonbMapper;
import com.sitefilm.etl.domain.model.dictionaries.Career;
import com.sitefilm.etl.domain.model.person.CareerType;
import com.sitefilm.etl.domain.port.repository.CareerRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;

@Repository
public class CareerRepositoryAdapter extends AbstractDictionaryRepository<Career> implements CareerRepositoryPort {
    private static final String UPSERT = """
        INSERT INTO content_service.careers(type, translations)
        VALUES (?, ?::jsonb)
        ON CONFLICT (type, (COALESCE(translations->>'en-US', '')))
        DO UPDATE SET translations = excluded.translations
    """;

    private static final String UPSERT_RETURNING = UPSERT + " RETURNING id, type, translations";

    private static final String SELECT_ALL = "SELECT * FROM content_service.careers";

    public CareerRepositoryAdapter(JdbcTemplate jdbcTemplate, JsonbMapper jsonbMapper) {
        super(jdbcTemplate, jsonbMapper);
    }

    @Override
    protected String upsertSql() { return UPSERT; }

    @Override
    protected String upsertReturningSql() { return UPSERT_RETURNING; }

    @Override
    protected String selectAllSql() { return SELECT_ALL; }

    @Override
    protected RowMapper<Career> rowMapper() {
        return (rs, rowNum) -> new Career(
                rs.getShort("id"),
                CareerType.fromId(rs.getShort("type")),
                jsonbMapper.readTranslations(rs.getString("translations"))
        );
    }

    @Override
    protected void bindBatchParams(PreparedStatement ps, Career career) throws SQLException {
        ps.setShort(1, career.getType().getId());
        ps.setObject(2, jsonbMapper.toJson(career.getTranslations()), Types.OTHER);
    }

    @Override
    protected Object[] singleArgs(Career career) {
        return new Object[]{career.getType().getId(), jsonbMapper.toJson(career.getTranslations())};
    }
}