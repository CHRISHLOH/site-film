package com.sitefilm.etl.domain.model.enums;

import lombok.Getter;

/**
 * Пространство внешних id внутри источника (колонка kind в content_service.external_ref).
 *
 * <p>У TMDB movie 550 и tv 550 — разные объекты, поэтому kind входит в уникальный ключ
 * (source, kind, external_id) вместе с source, а не entity_type нашей сущности.
 *
 * <p>Значения зафиксированы в db.changelog-010.sql и меняться не должны.
 */
@Getter
public enum ExternalRefKind {
    TMDB_MOVIE((short) 1),
    TMDB_TV((short) 2),
    TMDB_PERSON((short) 3),
    TMDB_COLLECTION((short) 4),
    TMDB_SEASON((short) 5),
    TMDB_EPISODE((short) 6),
    ANILIST_MEDIA((short) 7),
    ANILIST_CHARACTER((short) 8),
    ANILIST_STAFF((short) 9);

    private final short value;

    ExternalRefKind(short value) {
        this.value = value;
    }

    public static ExternalRefKind fromValue(short value) {
        for (ExternalRefKind kind : values()) {
            if (kind.value == value) return kind;
        }
        throw new IllegalArgumentException("Unknown ExternalRefKind value: " + value);
    }
}
