package com.sitefilm.etl.infrastructure.persistense.tmdb;

import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.content.Content;
import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import com.sitefilm.etl.domain.model.content.enums.ContentType;
import com.sitefilm.etl.domain.model.enums.ExternalRefEntityType;
import com.sitefilm.etl.domain.model.enums.ExternalRefKind;
import com.sitefilm.etl.domain.port.repository.ContentRepositoryPort;
import com.sitefilm.etl.domain.port.repository.ExternalRefRepositoryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ContentRepositoryAdapter implements ContentRepositoryPort {

    private final JdbcTemplate jdbcTemplate;
    private final ExternalRefRepositoryPort externalRefRepository;

    public ContentRepositoryAdapter(JdbcTemplate jdbcTemplate, ExternalRefRepositoryPort externalRefRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.externalRefRepository = externalRefRepository;
    }

    public Long saveContent(Content content) {
        ExternalRefKind kind = kindFor(content);
        Long existingId = externalRefRepository.findEntityId(content.getSource(), kind, content.getExternalId());
        if (existingId != null) {
            jdbcTemplate.update(
                    """
                    UPDATE content_service.content
                    SET original_title = COALESCE(?, original_title),
                        content_status_id = COALESCE(?, content_status_id),
                        age_rating_id = COALESCE(?, age_rating_id),
                        poster_url = COALESCE(?, poster_url),
                        original_language_id = COALESCE(?, original_language_id),
                        media_format_id = COALESCE(?, media_format_id),
                        is_adult = COALESCE(?, is_adult),
                        origin_country_id = COALESCE(?, origin_country_id),
                        updated_at = NOW()
                    WHERE id = ?
                    """,
                    content.getOriginalTitle(),
                    content.getStatusId(),
                    content.getAgeRating() == null ? null : content.getAgeRating().getId(),
                    content.getPosterUrl(),
                    content.getOriginalLanguageId(),
                    content.getMediaFormatId(),
                    content.getIsAdult(),
                    content.getOriginCountryId(),
                    existingId
            );
            return existingId;
        }

        Long id = jdbcTemplate.queryForObject(
                """
                INSERT INTO content_service.content(original_title, content_type, content_status_id, age_rating_id, poster_url, original_language_id, media_format_id, is_adult, origin_country_id)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """,
                (rs, _) -> rs.getLong("id"),
                content.getOriginalTitle(),
                content.getContentType().getContentTypeId(),
                content.getStatusId(),
                content.getAgeRating() == null ? null : content.getAgeRating().getId(),
                content.getPosterUrl(),
                content.getOriginalLanguageId(),
                content.getMediaFormatId(),
                Boolean.TRUE.equals(content.getIsAdult()),
                content.getOriginCountryId()
        );
        externalRefRepository.saveRef(content.getSource(), kind, content.getExternalId(), ExternalRefEntityType.CONTENT, id);
        return id;
    }

    private static ExternalRefKind kindFor(Content content) {
        if (content.getSource() == Source.ANILIST) {
            return ExternalRefKind.ANILIST_MEDIA;
        }
        return content.getContentType() == ContentType.MOVIE
                ? ExternalRefKind.TMDB_MOVIE
                : ExternalRefKind.TMDB_TV;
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
