package com.sitefilm.etl.infrastructure.persistense.tmdb.repository;

import com.sitefilm.etl.domain.model.ref.ContentTag;
import com.sitefilm.etl.domain.port.repository.ContentTagRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ContentTagRepositoryAdapter implements ContentTagRepositoryPort {

    private final JdbcTemplate jdbcTemplate;

    public ContentTagRepositoryAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void saveTags(List<ContentTag> tags, Long contentId) {
        if (tags == null || tags.isEmpty()) {
            return;
        }
        String sql = """
                INSERT INTO content_service.content_tags(content_id, tag_id, rank, is_spoiler)
                VALUES (?, ?, ?, ?)
                ON CONFLICT (content_id, tag_id) DO UPDATE SET
                    rank = GREATEST(content_tags.rank, EXCLUDED.rank),
                    is_spoiler = (content_tags.is_spoiler OR EXCLUDED.is_spoiler)
                """;
        jdbcTemplate.batchUpdate(
                sql,
                tags,
                tags.size(),
                (ps, tag) -> {
                    ps.setLong(1, contentId);
                    ps.setObject(2, tag.tagId());
                    ps.setObject(3, tag.rank());
                    ps.setBoolean(4, Boolean.TRUE.equals(tag.isSpoiler()));
                }
        );
    }
}
