package com.sitefilm.etl.infrastructure.persistense.tmdb.repository;

import com.sitefilm.etl.configuration.convert.JsonbMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public abstract class AbstractDictionaryRepository<T> {

    private static final int BATCH_CHUNK_SIZE = 500;

    protected final JdbcTemplate jdbcTemplate;
    protected final JsonbMapper jsonbMapper;

    protected AbstractDictionaryRepository(JdbcTemplate jdbcTemplate, JsonbMapper jsonbMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.jsonbMapper = jsonbMapper;
    }

    protected abstract String upsertSql();
    protected abstract String upsertReturningSql();
    protected abstract String selectAllSql();
    protected abstract RowMapper<T> rowMapper();
    protected abstract void bindBatchParams(PreparedStatement ps, T item) throws SQLException;
    protected abstract Object[] singleArgs(T item);

    public void saveAll(List<T> items) {
        if (items.isEmpty()) return;
        for (int from = 0; from < items.size(); from += BATCH_CHUNK_SIZE) {
            List<T> chunk = items.subList(from, Math.min(from + BATCH_CHUNK_SIZE, items.size()));
            jdbcTemplate.batchUpdate(upsertSql(), chunk, chunk.size(), this::bindBatchParams);
        }
    }

    public T save(T item) {
        return jdbcTemplate.queryForObject(upsertReturningSql(), rowMapper(), singleArgs(item));
    }

    public List<T> findAll() {
        return jdbcTemplate.query(selectAllSql(), rowMapper());
    }
}
