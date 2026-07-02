package org.sitefilm.contentservice.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.sitefilm.contentservice.domain.enums.ContentStatus;
import org.sitefilm.contentservice.domain.enums.ContentType;
import org.sitefilm.contentservice.domain.enums.Source;
import org.sitefilm.contentservice.infrastructure.persistence.converter.ContentStatusConverter;
import org.sitefilm.contentservice.infrastructure.persistence.converter.ContentTypeConverter;
import org.sitefilm.contentservice.infrastructure.persistence.converter.SourceConverter;

import java.time.Instant;

@Entity
@Table(name = "content", schema = "content_service")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "original_title", nullable = false)
    private String originalTitle;

    @Convert(converter = ContentTypeConverter.class)
    @Column(name = "content_type")
    private ContentType contentType;

    @Column(name = "poster_url")
    private String posterUrl;

    @Convert(converter = ContentStatusConverter.class)
    @Column(name = "status")
    private ContentStatus status;

    @Column(name = "age_rating", length = 5)
    private String ageRating;

    @Column(name = "external_id")
    private Long externalId;

    @Convert(converter = SourceConverter.class)
    @Column(name = "source")
    private Source source;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;
}