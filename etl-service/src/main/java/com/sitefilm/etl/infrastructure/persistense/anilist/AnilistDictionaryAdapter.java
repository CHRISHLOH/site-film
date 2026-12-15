package com.sitefilm.etl.infrastructure.persistense.anilist;

import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.dictionaries.Career;
import com.sitefilm.etl.domain.model.enums.DictionaryType;
import com.sitefilm.etl.domain.model.person.CareerType;
import com.sitefilm.etl.domain.port.repository.AnilistDictionaryPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Резолв словарей AniList (source = 2) параметризованными запросами
 * к content_service.dictionary_external_mappings и content_service.genres.
 * Результаты (включая пустые) кэшируются: маппинги в рантайме не меняются.
 */
@Slf4j
@Repository
public class AnilistDictionaryAdapter implements AnilistDictionaryPort {

    private static final short ANILIST_SOURCE = Source.ANILIST.getId();

    private static final short GENRE_ENTITY_TYPE = DictionaryType.GENRE.getValue();
    private static final short CAREER_ENTITY_TYPE = DictionaryType.CAREER.getValue();
    private static final short TAG_ENTITY_TYPE = DictionaryType.TAG.getValue();
    private static final short RELATION_TYPE_ENTITY_TYPE = DictionaryType.RELATION_TYPE.getValue();

    private static final String SELECT_MAPPINGS = """
            SELECT canonical_id
            FROM content_service.dictionary_external_mappings
            WHERE entity_type = ? AND source = ? AND external_key = ?
            """;

    private static final String SELECT_GENRE_BY_CODE = """
            SELECT id
            FROM content_service.genres
            WHERE code = ?
            """;

    private static final String SOURCE_KEY_PREFIX = "SOURCE:";
    private static final String CAREER_KEY_PREFIX = "ANILIST:";

    private static final String SELECT_CAREER_BY_ROLE = """
            SELECT c.id, c.type
            FROM content_service.careers c
            JOIN content_service.dictionary_external_mappings m
                ON m.canonical_id = c.id
            WHERE m.entity_type = ? AND m.source = ? AND m.external_key = ?
            """;

    private final JdbcTemplate jdbcTemplate;

    private final Map<String, List<Short>> genreIdsCache = new ConcurrentHashMap<>();
    private final Map<String, List<Short>> tagIdsCache = new ConcurrentHashMap<>();
    private final Map<String, Optional<Short>> sourceTagIdsCache = new ConcurrentHashMap<>();
    private final Map<String, Optional<Short>> genreIdByCodeCache = new ConcurrentHashMap<>();
    private final Map<String, Career> careerByRoleCache = new ConcurrentHashMap<>();
    private final Map<String, Optional<Short>> relationTypeIdsCache = new ConcurrentHashMap<>();

    public AnilistDictionaryAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Short> genreIdsByName(String name) {
        if (name == null || name.isBlank()) {
            return List.of();
        }
        return genreIdsCache.computeIfAbsent(name, key -> selectCanonicalIds(GENRE_ENTITY_TYPE, key));
    }

    @Override
    public List<Short> tagIdsByAnilistId(Long tagId) {
        if (tagId == null) {
            return List.of();
        }
        String key = String.valueOf(tagId);
        return tagIdsCache.computeIfAbsent(key, k -> selectCanonicalIds(TAG_ENTITY_TYPE, k));
    }

    @Override
    public Short sourceTagId(String sourceEnum) {
        if (sourceEnum == null || sourceEnum.isBlank()) {
            return null;
        }
        return sourceTagIdsCache.computeIfAbsent(sourceEnum, key -> firstCanonicalId(TAG_ENTITY_TYPE, SOURCE_KEY_PREFIX + key))
                .orElse(null);
    }

    @Override
    public Short genreIdByCode(String code) {
        if (code == null || code.isBlank()) {
            return null;
        }
        return genreIdByCodeCache.computeIfAbsent(code, key -> Optional.ofNullable(selectGenreIdByCode(key)))
                .orElse(null);
    }

    @Override
    public Career careerByRole(String normalizedRole) {
        if (normalizedRole == null || normalizedRole.isBlank()) {
            return null;
        }
        return careerByRoleCache.computeIfAbsent(normalizedRole, this::selectCareerByRole);
    }

    @Override
    public Short relationTypeId(String relationType) {
        if (relationType == null || relationType.isBlank()) {
            return null;
        }
        return relationTypeIdsCache.computeIfAbsent(
                        relationType,
                        key -> firstCanonicalId(RELATION_TYPE_ENTITY_TYPE, key))
                .orElse(null);
    }

    private Career selectCareerByRole(String normalizedRole) {
        List<Career> careers = jdbcTemplate.query(
                SELECT_CAREER_BY_ROLE,
                (rs, rowNum) -> new Career(
                        rs.getShort("id"),
                        CareerType.fromId(rs.getShort("type")),
                        Map.of()
                ),
                CAREER_ENTITY_TYPE,
                ANILIST_SOURCE,
                CAREER_KEY_PREFIX + normalizedRole
        );
        if (careers.isEmpty()) {
            log.debug("Нет маппинга AniList для роли: {}", normalizedRole);
            return null;
        }
        return careers.get(0);
    }

    private List<Short> selectCanonicalIds(short entityType, String externalKey) {
        List<Short> ids = jdbcTemplate.query(
                SELECT_MAPPINGS,
                (rs, rowNum) -> rs.getShort("canonical_id"),
                entityType,
                ANILIST_SOURCE,
                externalKey
        );
        if (ids.isEmpty()) {
            log.debug("Нет маппинга AniList: entityType={}, externalKey={}", entityType, externalKey);
            return List.of();
        }
        return List.copyOf(ids);
    }

    private Optional<Short> firstCanonicalId(short entityType, String externalKey) {
        return selectCanonicalIds(entityType, externalKey).stream().findFirst();
    }

    private Short selectGenreIdByCode(String code) {
        List<Short> ids = jdbcTemplate.query(
                SELECT_GENRE_BY_CODE,
                (rs, rowNum) -> rs.getShort("id"),
                code
        );
        if (ids.isEmpty()) {
            log.debug("Нет жанра с кодом: {}", code);
            return null;
        }
        return ids.get(0);
    }
}
