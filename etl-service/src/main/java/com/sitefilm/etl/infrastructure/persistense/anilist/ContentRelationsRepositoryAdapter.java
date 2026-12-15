package com.sitefilm.etl.infrastructure.persistense.anilist;

import com.sitefilm.etl.domain.model.ref.ContentRelation;
import com.sitefilm.etl.domain.port.repository.ContentRelationsRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ContentRelationsRepositoryAdapter implements ContentRelationsRepositoryPort {

    private final JdbcTemplate jdbcTemplate;

    public ContentRelationsRepositoryAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void saveRelations(List<ContentRelation> relations) {
        if (relations == null || relations.isEmpty()) {
            return;
        }
        String sql = """
                INSERT INTO content_service.content_relations(from_content_id, to_content_id, relation_type_id, source)
                VALUES (?, ?, ?, ?)
                ON CONFLICT (from_content_id, to_content_id, relation_type_id) DO NOTHING
                """;
        jdbcTemplate.batchUpdate(
                sql,
                relations,
                relations.size(),
                (ps, relation) -> {
                    ps.setLong(1, relation.fromContentId());
                    ps.setLong(2, relation.toContentId());
                    ps.setShort(3, relation.relationTypeId());
                    ps.setShort(4, relation.source());
                }
        );
    }
}
