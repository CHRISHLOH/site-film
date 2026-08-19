package com.sitefilm.etl.infrastructure.persistense.anilist;

import com.sitefilm.etl.domain.model.ref.ContentCharacter;
import com.sitefilm.etl.domain.port.repository.ContentCharacterRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ContentCharacterRepositoryAdapter implements ContentCharacterRepositoryPort {
    private static final String SAVE_BATCH = """
            INSERT INTO content_service.content_characters(content_id, character_id, role)
            VALUES (?, ?, ?)
            ON CONFLICT (content_id, character_id) DO NOTHING
            """;

    private final JdbcTemplate jdbcTemplate;

    public ContentCharacterRepositoryAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void saveContentCharacters(List<ContentCharacter> contentCharacters) {
        if (contentCharacters == null || contentCharacters.isEmpty()) return;
        jdbcTemplate.batchUpdate(
                SAVE_BATCH,
                contentCharacters,
                contentCharacters.size(),
                (ps, cc) -> {
                    ps.setLong(1, cc.contentId());
                    ps.setLong(2, cc.characterId());
                    ps.setString(3, cc.role());
                }
        );
    }

    @Override
    public void saveOneContentCharacter(ContentCharacter contentCharacter) {
        jdbcTemplate.update(
                SAVE_BATCH,
                ps -> {
                    ps.setLong(1, contentCharacter.contentId());
                    ps.setLong(2, contentCharacter.characterId());
                    ps.setString(3, contentCharacter.role());
                }
        );
    }
}
