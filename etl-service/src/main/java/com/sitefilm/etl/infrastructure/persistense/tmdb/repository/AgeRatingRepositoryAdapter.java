package com.sitefilm.etl.infrastructure.persistense.tmdb.repository;

import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.enums.DictionaryType;
import com.sitefilm.etl.domain.port.repository.AgeRatingRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class AgeRatingRepositoryAdapter implements AgeRatingRepositoryPort {

    private static final short ENTITY_TYPE = DictionaryType.AGE_RATING.getValue();

    private static final String SELECT_MAPPING = """
            SELECT canonical_id
            FROM content_service.dictionary_external_mappings
            WHERE entity_type = ? AND source = ? AND external_key = ?
            """;

    private final JdbcTemplate jdbcTemplate;
    private final Map<String, Short> mappingCache = new ConcurrentHashMap<>();

    public AgeRatingRepositoryAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Short resolveId(Source source, String externalKey) {
        if (source == null || externalKey == null || externalKey.isBlank()) {
            return null;
        }
        String cacheKey = source.getId() + "|" + externalKey;
        Short cached = mappingCache.get(cacheKey);
        if (cached != null) {
            return cached;
        }
        List<Short> ids = jdbcTemplate.query(
                SELECT_MAPPING,
                (rs, _) -> rs.getShort("canonical_id"),
                ENTITY_TYPE,
                source.getId(),
                externalKey
        );
        if (ids.isEmpty()) {
            return null;
        }
        Short resolved = ids.getFirst();
        mappingCache.put(cacheKey, resolved);
        return resolved;
    }
}
