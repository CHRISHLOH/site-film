package com.sitefilm.etl.infrastructure.persistense.tmdb.repository;

import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.enums.DictionaryType;
import com.sitefilm.etl.domain.port.repository.MediaFormatRepositoryPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Резолв формата медиа через content_service.dictionary_external_mappings
 * (entity_type = 8 MEDIA_FORMAT). Неизвестный формат — ошибка данных:
 * возвращается null и в кэш не попадает.
 */
@Slf4j
@Repository
public class MediaFormatRepositoryAdapter implements MediaFormatRepositoryPort {

    private static final short ENTITY_TYPE = DictionaryType.MEDIA_FORMAT.getValue();

    private static final String SELECT_MAPPING = """
            SELECT canonical_id
            FROM content_service.dictionary_external_mappings
            WHERE entity_type = ? AND source = ? AND external_key = ?
            """;

    private final JdbcTemplate jdbcTemplate;
    private final Map<String, Short> mappingCache = new ConcurrentHashMap<>();

    public MediaFormatRepositoryAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Short resolveId(Source source, String externalKey) {
        if (source == null || externalKey == null || externalKey.isBlank()) {
            log.warn("Неизвестный формат медиа: source={}, externalKey={} — маппинг отсутствует", source, externalKey);
            return null;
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
            log.warn("Неизвестный формат медиа: source={}, externalKey={} — маппинг отсутствует", source, externalKey);
            return null;
        }
        Short resolved = ids.get(0);
        if (resolved != null) {
            mappingCache.put(cacheKey, resolved);
        }
        return resolved;
    }
}
