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
import org.sitefilm.contentservice.domain.enums.Gender;
import org.sitefilm.contentservice.domain.enums.Source;
import org.sitefilm.contentservice.infrastructure.persistence.converter.GenderConverter;
import org.sitefilm.contentservice.infrastructure.persistence.converter.SourceConverter;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "persons", schema = "content_service")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "original_name", nullable = false, length = 200)
    private String originalName;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(name = "death_date")
    private LocalDate deathDate;

    @Convert(converter = GenderConverter.class)
    @Column(name = "gender")
    private Gender gender;

    @Column(name = "birth_place", columnDefinition = "TEXT")
    private String birthPlace;

    @Column(name = "known_as")
    private Short knownAs;

    @Column(name = "photo_url", columnDefinition = "TEXT")
    private String photoUrl;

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