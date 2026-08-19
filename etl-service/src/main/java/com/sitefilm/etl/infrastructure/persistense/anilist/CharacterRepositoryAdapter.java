package com.sitefilm.etl.infrastructure.persistense.anilist;

import com.sitefilm.etl.domain.model.character.Character;
import com.sitefilm.etl.domain.model.character.CharacterIds;
import com.sitefilm.etl.domain.port.repository.CharacterRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;

@Repository
public class CharacterRepositoryAdapter implements CharacterRepositoryPort {
    private static final String SAVE_BATCH = """
            INSERT INTO content_service.characters(external_id, original_name, native_name, image_url, description, source)
            VALUES (?, ?, ?, ?, ?, ?)
            ON CONFLICT (external_id, source) DO NOTHING
            """;

    private static final String SAVE_ONE = SAVE_BATCH;

    private static final String FIND_BY_EXTERNAL_IDS = """
            SELECT id, external_id
            FROM content_service.characters
            WHERE external_id IN (:externalIds)
            """;

    private final JdbcTemplate jdbcTemplate;
    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    public CharacterRepositoryAdapter(JdbcTemplate jdbcTemplate,
                                      NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
    }

    @Override
    public void saveCharacters(List<Character> characters) {
        if (characters == null || characters.isEmpty()) return;
        jdbcTemplate.batchUpdate(
                SAVE_BATCH,
                characters,
                characters.size(),
                (ps, c) -> {
                    ps.setObject(1, c.getExternalId());
                    ps.setString(2, c.getOriginalName());
                    ps.setString(3, c.getNativeName());
                    ps.setString(4, c.getImageUrl());
                    ps.setString(5, c.getDescription());
                    ps.setShort(6, c.getSource().getId());
                }
        );
    }

    @Override
    public void saveOneCharacter(Character character) {
        jdbcTemplate.update(
                SAVE_ONE,
                ps -> {
                    ps.setObject(1, character.getExternalId());
                    ps.setString(2, character.getOriginalName());
                    ps.setString(3, character.getNativeName());
                    ps.setString(4, character.getImageUrl());
                    ps.setString(5, character.getDescription());
                    ps.setShort(6, character.getSource().getId());
                }
        );
    }

    @Override
    public List<CharacterIds> getCharactersWithIds(List<Long> externalIds) {
        if (externalIds == null || externalIds.isEmpty()) {
            return Collections.emptyList();
        }
        List<CharacterIds> result = new java.util.ArrayList<>();
        int chunkSize = 1000;
        for (int i = 0; i < externalIds.size(); i += chunkSize) {
            List<Long> chunk = externalIds.subList(i, Math.min(i + chunkSize, externalIds.size()));
            result.addAll(namedParameterJdbcTemplate.query(
                    FIND_BY_EXTERNAL_IDS,
                    new MapSqlParameterSource("externalIds", chunk),
                    (rs, _) -> new CharacterIds(
                            rs.getLong("id"),
                            rs.getLong("external_id")
                    )
            ));
        }
        return result;
    }
}
