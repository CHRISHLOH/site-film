package com.sitefilm.etl.infrastructure.persistense;

import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.enums.ExternalRefEntityType;
import com.sitefilm.etl.domain.model.enums.ExternalRefKind;
import com.sitefilm.etl.domain.model.ref.ExternalRefRow;
import com.sitefilm.etl.domain.port.repository.ExternalRefRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class ExternalRefRepositoryAdapter implements ExternalRefRepositoryPort {

    private static final int CHUNK_SIZE = 1000;

    private final JdbcTemplate jdbcTemplate;
    private final NamedParameterJdbcTemplate namedJdbc;

    public ExternalRefRepositoryAdapter(JdbcTemplate jdbcTemplate, NamedParameterJdbcTemplate namedJdbc) {
        this.jdbcTemplate = jdbcTemplate;
        this.namedJdbc = namedJdbc;
    }

    @Override
    public Long findEntityId(Source source, ExternalRefKind kind, long externalId) {
        List<Long> ids = jdbcTemplate.queryForList(
                """
                SELECT entity_id FROM content_service.external_ref
                WHERE source = ? AND kind = ? AND external_id = ?
                """,
                Long.class,
                source.getId(), kind.getValue(), externalId
        );
        return ids.isEmpty() ? null : ids.getFirst();
    }

    @Override
    public Map<Long, Long> findEntityIds(Source source, ExternalRefKind kind, List<Long> externalIds) {
        if (externalIds == null || externalIds.isEmpty()) {
            return Map.of();
        }
        Map<Long, Long> result = new HashMap<>();
        for (int i = 0; i < externalIds.size(); i += CHUNK_SIZE) {
            List<Long> chunk = externalIds.subList(i, Math.min(i + CHUNK_SIZE, externalIds.size()));
            namedJdbc.query(
                    """
                    SELECT external_id, entity_id FROM content_service.external_ref
                    WHERE source = :source AND kind = :kind AND external_id IN (:externalIds)
                    """,
                    new MapSqlParameterSource()
                            .addValue("source", source.getId())
                            .addValue("kind", kind.getValue())
                            .addValue("externalIds", chunk),
                    rs -> {
                        result.put(rs.getLong("external_id"), rs.getLong("entity_id"));
                    }
            );
        }
        return result;
    }

    @Override
    public void saveRef(Source source, ExternalRefKind kind, long externalId, ExternalRefEntityType entityType, long entityId) {
        jdbcTemplate.update(
                """
                INSERT INTO content_service.external_ref(source, kind, external_id, entity_type, entity_id)
                VALUES (?, ?, ?, ?, ?)
                ON CONFLICT (source, kind, external_id) DO NOTHING
                """,
                source.getId(), kind.getValue(), externalId, entityType.getValue(), entityId
        );
    }

    @Override
    public void saveRefs(List<ExternalRefRow> rows) {
        if (rows == null || rows.isEmpty()) return;
        for (int i = 0; i < rows.size(); i += CHUNK_SIZE) {
            List<ExternalRefRow> chunk = rows.subList(i, Math.min(i + CHUNK_SIZE, rows.size()));
            jdbcTemplate.batchUpdate(
                    """
                    INSERT INTO content_service.external_ref(source, kind, external_id, entity_type, entity_id)
                    VALUES (?, ?, ?, ?, ?)
                    ON CONFLICT (source, kind, external_id) DO NOTHING
                    """,
                    chunk,
                    chunk.size(),
                    (ps, row) -> {
                        ps.setShort(1, row.source());
                        ps.setShort(2, row.kind());
                        ps.setLong(3, row.externalId());
                        ps.setShort(4, row.entityType());
                        ps.setLong(5, row.entityId());
                    }
            );
        }
    }
}
