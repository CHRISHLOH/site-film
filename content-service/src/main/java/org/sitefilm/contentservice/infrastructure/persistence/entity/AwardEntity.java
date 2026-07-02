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
@Table(name = "awards", schema = "content_service")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AwardEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "machine_name", nullable = false, unique = true, length = 100)
    private String machineName;

    @Column(name = "logo_url")
    private String logoUrl;

    @Column(name = "country_id")
    private Long countryId;

    @Column(name = "founded_year")
    private Integer foundedYear;

    @Convert(converter = JsonbTranslationsConverter.class)
    @Column(name = "translations", nullable = false, columnDefinition = "jsonb")
    private Map<String, String> translations;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}