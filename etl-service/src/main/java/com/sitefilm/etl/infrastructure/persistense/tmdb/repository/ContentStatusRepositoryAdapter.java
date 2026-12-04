package com.sitefilm.etl.infrastructure.persistense.tmdb.repository;

import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.enums.DictionaryType;
import com.sitefilm.etl.domain.port.repository.ContentStatusRepositoryPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Repository
public class ContentStatusRepositoryAdapter implements ContentStatusRepositoryPort {

    private static final short ENTITY_TYPE = DictionaryType.CONTENT_STATUS.getValue();

    private static final String SELECT_MAPPING = """
            SELECT canonical_id
            FROM content_service.dictionary_external_mappings
            WHERE entity_type = ? AND source = ? AND external_key = ?
            """;

    private static final String SELECT_UNKNOWN = """
            SELECT id
            FROM content_service.content_status
            WHERE name = 'UNKNOWN'
            """;

    private final JdbcTemplate jdbcTemplate;
    private final Map<String, Short> mappingCache = new ConcurrentHashMap<>();

    private volatile Short unknownId;

    public ContentStatusRepositoryAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Short resolveId(Source source, String externalKey) {
        if (source == null || externalKey == null || externalKey.isBlank()) {
            return unknownId();
        }
        String cacheKey = source.getId() + "|" + externalKey;
        Short cached = mappingCache.get(cacheKey);
        if (cached != null) {
            return cached;
        }
        List<Short> ids = jdbcTemplate.query(
                SELECT_MAPPING,
                (rs, rowNum) -> rs.getShort("canonical_id"),
                ENTITY_TYPE,
                source.getId(),
                externalKey
        );
        if (ids.isEmpty()) {
            log.warn("Неизвестный статус контента: source={}, externalKey={} — подставлен UNKNOWN", source, externalKey);
        }
        Short resolved = ids.isEmpty() ? unknownId() : ids.get(0);
        if (resolved != null) {
            mappingCache.put(cacheKey, resolved);
        }
        return resolved;
    }

    private Short unknownId() {
        Short cached = unknownId;
        if (cached != null) {
            return cached;
        }
        List<Short> ids = jdbcTemplate.query(
                SELECT_UNKNOWN,
                (rs, rowNum) -> rs.getShort("id")
        );
        if (ids.isEmpty()) {
            return null;
        }
        unknownId = ids.get(0);
        return unknownId;
    }
}
