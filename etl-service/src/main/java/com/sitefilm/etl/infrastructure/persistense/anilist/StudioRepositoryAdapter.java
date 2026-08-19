package com.sitefilm.etl.infrastructure.persistense.anilist;

import com.sitefilm.etl.domain.model.studio.Studio;
import com.sitefilm.etl.domain.model.studio.StudioIds;
import com.sitefilm.etl.domain.port.repository.StudioRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;

@Repository
public class StudioRepositoryAdapter implements StudioRepositoryPort {
    private static final String SAVE_BATCH = """
            INSERT INTO content_service.studios(external_id, name, source)
            VALUES (?, ?, ?)
            ON CONFLICT (external_id, source) DO NOTHING
            """;

    private static final String FIND_BY_EXTERNAL_IDS = """
            SELECT id, external_id
            FROM content_service.studios
            WHERE external_id IN (:externalIds)
            """;

    private final JdbcTemplate jdbcTemplate;
    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    public StudioRepositoryAdapter(JdbcTemplate jdbcTemplate,
                                   NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
    }

    @Override
    public void saveStudios(List<Studio> studios) {
        if (studios == null || studios.isEmpty()) return;
        jdbcTemplate.batchUpdate(
                SAVE_BATCH,
                studios,
                studios.size(),
                (ps, s) -> {
                    ps.setObject(1, s.getExternalId());
                    ps.setString(2, s.getName());
                    ps.setShort(3, s.getSource().getId());
                }
        );
    }

    @Override
    public void saveOneStudio(Studio studio) {
        jdbcTemplate.update(
                SAVE_BATCH,
                ps -> {
                    ps.setObject(1, studio.getExternalId());
                    ps.setString(2, studio.getName());
                    ps.setShort(3, studio.getSource().getId());
                }
        );
    }

    @Override
    public List<StudioIds> getStudiosWithIds(List<Long> externalIds) {
        if (externalIds == null || externalIds.isEmpty()) {
            return Collections.emptyList();
        }
        List<StudioIds> result = new java.util.ArrayList<>();
        int chunkSize = 1000;
        for (int i = 0; i < externalIds.size(); i += chunkSize) {
            List<Long> chunk = externalIds.subList(i, Math.min(i + chunkSize, externalIds.size()));
            result.addAll(namedParameterJdbcTemplate.query(
                    FIND_BY_EXTERNAL_IDS,
                    new MapSqlParameterSource("externalIds", chunk),
                    (rs, _) -> new StudioIds(
                            rs.getLong("id"),
                            rs.getLong("external_id")
                    )
            ));
        }
        return result;
    }
}
