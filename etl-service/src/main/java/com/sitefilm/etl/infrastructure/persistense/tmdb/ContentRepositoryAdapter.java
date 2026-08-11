package com.sitefilm.etl.infrastructure.persistense.tmdb;

import com.sitefilm.etl.domain.model.content.Content;
import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import com.sitefilm.etl.domain.port.repository.ContentRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ContentRepositoryAdapter implements ContentRepositoryPort {

    private final JdbcTemplate jdbcTemplate;

    public ContentRepositoryAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Long saveContent(Content content) {
        String sql = """
                INSERT INTO content_service.content(original_title, content_type, status, poster_url, external_id, source)
                VALUES (?, ?, ?, ?, ?, ?)
                ON CONFLICT (content_type, external_id, source) DO UPDATE SET
                    original_title = COALESCE(EXCLUDED.original_title, content.original_title),
                    status = COALESCE(EXCLUDED.status, content.status),
                    poster_url = COALESCE(EXCLUDED.poster_url, content.poster_url),
                    updated_at = NOW()
                RETURNING id,  original_title, content_type, poster_url, status, age_rating, external_id, source
                """;

        return jdbcTemplate.queryForObject(
                sql,
                (rs, rowNum) ->
                        rs.getLong("id"),
                content.getOriginalTitle(),
                content.getContentType().getContentTypeId(),
                content.getStatus().getId(),
                content.getPosterUrl(),
                content.getExternalId(),
                content.getSource().getId()
        );
    }

    public void saveTranslations(List<DataContentTranslation> translations, Long contentId) {
        String sql = """
        INSERT INTO content_service.content_translations
        (content_id, locale, title, description, plot_summary)
        VALUES (?, ?, ?, ?, ?)
        ON CONFLICT (content_id, locale) DO NOTHING
        """;
        jdbcTemplate.batchUpdate(
                sql,
                translations,
                translations.size(),
                (ps, translation) -> {
                    ps.setLong(1, contentId);
                    ps.setString(2, translation.locale());
                    ps.setString(3, translation.title());
                    ps.setString(4, translation.description());
                    ps.setString(5, translation.plotSummary());
                }
        );
    }

    public void saveOneTranslation(DataContentTranslation translation, Long contentId) {
        String sql = """
        INSERT INTO content_service.content_translations
        (content_id, locale, title, description, plot_summary)
        VALUES (?, ?, ?, ?, ?)
        ON CONFLICT (content_id, locale) DO NOTHING
        """;
        jdbcTemplate.update(
                sql,
                ps -> {
                    ps.setLong(1, contentId);
                    ps.setString(2, translation.locale());
                    ps.setString(3, translation.title());
                    ps.setString(4, translation.description());
                    ps.setString(5, translation.plotSummary());
                }
        );
    }
}
