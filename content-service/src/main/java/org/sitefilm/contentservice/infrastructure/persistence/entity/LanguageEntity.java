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

import java.util.Map;

@Entity
@Table(name = "languages", schema = "content_service")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LanguageEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "iso_639_1", nullable = false, unique = true, length = 3)
    private String iso6391;

    @Convert(converter = JsonbTranslationsConverter.class)
    @Column(name = "translations", nullable = false, columnDefinition = "jsonb")
    private Map<String, String> translations;
}