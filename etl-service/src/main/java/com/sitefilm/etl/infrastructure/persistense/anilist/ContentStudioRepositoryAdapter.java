package com.sitefilm.etl.infrastructure.persistense.anilist;

import com.sitefilm.etl.domain.model.ref.ContentStudio;
import com.sitefilm.etl.domain.port.repository.ContentStudioRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ContentStudioRepositoryAdapter implements ContentStudioRepositoryPort {
    private static final String SAVE_BATCH = """
            INSERT INTO content_service.content_studios(content_id, studio_id, is_main)
            VALUES (?, ?, ?)
            ON CONFLICT (content_id, studio_id) DO NOTHING
            """;

    private final JdbcTemplate jdbcTemplate;

    public ContentStudioRepositoryAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void saveContentStudios(List<ContentStudio> contentStudios) {
        if (contentStudios == null || contentStudios.isEmpty()) return;
        jdbcTemplate.batchUpdate(
                SAVE_BATCH,
                contentStudios,
                contentStudios.size(),
                (ps, cs) -> {
                    ps.setLong(1, cs.contentId());
                    ps.setLong(2, cs.studioId());
                    ps.setBoolean(3, cs.isMain());
                }
        );
    }

    @Override
    public void saveOneContentStudio(ContentStudio contentStudio) {
        jdbcTemplate.update(
                SAVE_BATCH,
                ps -> {
                    ps.setLong(1, contentStudio.contentId());
                    ps.setLong(2, contentStudio.studioId());
                    ps.setBoolean(3, contentStudio.isMain());
                }
        );
    }
}
