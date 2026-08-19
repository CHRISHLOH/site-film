package com.sitefilm.etl.infrastructure.persistense.anilist;

import com.sitefilm.etl.domain.model.tag.Tag;
import com.sitefilm.etl.domain.model.tag.TagIds;
import com.sitefilm.etl.domain.port.repository.TagRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;

@Repository
public class TagRepositoryAdapter implements TagRepositoryPort {
    private static final String SAVE_BATCH = """
            INSERT INTO content_service.tags(external_id, name, source)
            VALUES (?, ?, ?)
            ON CONFLICT (external_id, source) DO NOTHING
            """;

    private static final String FIND_BY_EXTERNAL_IDS = """
            SELECT id, external_id
            FROM content_service.tags
            WHERE external_id IN (:externalIds)
            """;

    private final JdbcTemplate jdbcTemplate;
    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    public TagRepositoryAdapter(JdbcTemplate jdbcTemplate,
                                NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
    }

    @Override
    public void saveTags(List<Tag> tags) {
        if (tags == null || tags.isEmpty()) return;
        jdbcTemplate.batchUpdate(
                SAVE_BATCH,
                tags,
                tags.size(),
                (ps, t) -> {
                    ps.setObject(1, t.getExternalId());
                    ps.setString(2, t.getName());
                    ps.setShort(3, t.getSource().getId());
                }
        );
    }

    @Override
    public void saveOneTag(Tag tag) {
        jdbcTemplate.update(
                SAVE_BATCH,
                ps -> {
                    ps.setObject(1, tag.getExternalId());
                    ps.setString(2, tag.getName());
                    ps.setShort(3, tag.getSource().getId());
                }
        );
    }

    @Override
    public List<TagIds> getTagsWithIds(List<Long> externalIds) {
        if (externalIds == null || externalIds.isEmpty()) {
            return Collections.emptyList();
        }
        List<TagIds> result = new java.util.ArrayList<>();
        int chunkSize = 1000;
        for (int i = 0; i < externalIds.size(); i += chunkSize) {
            List<Long> chunk = externalIds.subList(i, Math.min(i + chunkSize, externalIds.size()));
            result.addAll(namedParameterJdbcTemplate.query(
                    FIND_BY_EXTERNAL_IDS,
                    new MapSqlParameterSource("externalIds", chunk),
                    (rs, _) -> new TagIds(
                            rs.getLong("id"),
                            rs.getLong("external_id")
                    )
            ));
        }
        return result;
    }
}
