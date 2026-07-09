package com.sitefilm.etl.infrastructure.persistense.tmdb.repository;

import com.sitefilm.etl.configuration.convert.JsonbMapper;
import com.sitefilm.etl.domain.model.dictionaries.Country;
import com.sitefilm.etl.domain.port.repository.CountryRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;

@Repository
public class CountryRepositoryAdapter extends AbstractDictionaryRepository<Country> implements CountryRepositoryPort {
    private static final String UPSERT = """
        INSERT INTO content_service.countries(iso_3166_1, translations)
        VALUES (?, ?::jsonb)
        ON CONFLICT (iso_3166_1) DO UPDATE
        SET translations = excluded.translations
        """;

    private static final String UPSERT_RETURNING = UPSERT + " RETURNING id, iso_3166_1, translations";

    private static final String SELECT_ALL = "SELECT * FROM content_service.countries";

    public CountryRepositoryAdapter(JdbcTemplate jdbcTemplate, JsonbMapper jsonbMapper) {
        super(jdbcTemplate, jsonbMapper);
    }

    @Override
    protected String upsertSql() { return UPSERT; }

    @Override
    protected String upsertReturningSql() { return UPSERT_RETURNING; }

    @Override
    protected String selectAllSql() { return SELECT_ALL; }

    @Override
    protected RowMapper<Country> rowMapper() {
        return (rs, rowNum) -> new Country(
                rs.getShort("id"),
                rs.getString("iso_3166_1"),
                jsonbMapper.readTranslations(rs.getString("translations"))
        );
    }

    @Override
    protected void bindBatchParams(PreparedStatement ps, Country country) throws SQLException {
        ps.setString(1, country.getIso_3166_1());
        ps.setObject(2, jsonbMapper.toJson(country.getTranslations()), Types.OTHER);
    }

    @Override
    protected Object[] singleArgs(Country country) {
        return new Object[]{country.getIso_3166_1(), jsonbMapper.toJson(country.getTranslations())};
    }
}