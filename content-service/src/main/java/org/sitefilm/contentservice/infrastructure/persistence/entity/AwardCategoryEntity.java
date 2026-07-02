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
import org.sitefilm.contentservice.infrastructure.persistence.converter.JsonbTranslationsConverter;

import java.time.Instant;
import java.util.Map;

@Entity
@Table(name = "award_categories", schema = "content_service")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AwardCategoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "award_id", nullable = false)
    private Long awardId;

    @Column(name = "machine_name", nullable = false, length = 100)
    private String machineName;

    @Convert(converter = JsonbTranslationsConverter.class)
    @Column(name = "translations", nullable = false, columnDefinition = "jsonb")
    private Map<String, String> translations;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}