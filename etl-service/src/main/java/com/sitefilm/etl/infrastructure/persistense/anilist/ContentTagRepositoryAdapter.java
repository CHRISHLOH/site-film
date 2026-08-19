package com.sitefilm.etl.infrastructure.persistense.anilist;

import com.sitefilm.etl.domain.model.ref.ContentTag;
import com.sitefilm.etl.domain.port.repository.ContentTagRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Types;
import java.util.List;

@Repository
public class ContentTagRepositoryAdapter implements ContentTagRepositoryPort {
    private static final String SAVE_BATCH = """
            INSERT INTO content_service.content_tags(content_id, tag_id, rank, is_spoiler)
            VALUES (?, ?, ?, ?)
            ON CONFLICT (content_id, tag_id) DO NOTHING
            """;

    private final JdbcTemplate jdbcTemplate;

    public ContentTagRepositoryAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void saveContentTags(List<ContentTag> contentTags) {
        if (contentTags == null || contentTags.isEmpty()) return;
        jdbcTemplate.batchUpdate(
                SAVE_BATCH,
                contentTags,
                contentTags.size(),
                (ps, ct) -> {
                    ps.setLong(1, ct.contentId());
                    ps.setLong(2, ct.tagId());
                    ps.setObject(3, ct.rank(), Types.SMALLINT);
                    ps.setBoolean(4, ct.isSpoiler());
                }
        );
    }

    @Override
    public void saveOneContentTag(ContentTag contentTag) {
        jdbcTemplate.update(
                SAVE_BATCH,
                ps -> {
                    ps.setLong(1, contentTag.contentId());
                    ps.setLong(2, contentTag.tagId());
                    ps.setObject(3, contentTag.rank(), Types.SMALLINT);
                    ps.setBoolean(4, contentTag.isSpoiler());
                }
        );
    }
}
