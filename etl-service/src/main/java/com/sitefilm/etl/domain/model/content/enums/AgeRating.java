package com.sitefilm.etl.domain.model.content.enums;

import lombok.Getter;

/**
 * Канонический возрастной рейтинг контента.
 *
 * <p>Значения зафиксированы в db.changelog-006.sql (таблица content_service.age_ratings)
 * и меняться не должны: {@code id} — это одновременно PK в БД и canonical_id
 * в {@code dictionary_external_mappings} (entity_type = 5 = AGE_RATING).
 *
 * <p>Сертификации TMDB приводятся к канону через {@code dictionary_external_mappings}
 * с ключом {@code "<ISO_3166_1>:<сертификация">}, например {@code US:PG-13}, {@code FR:M/18}.
 *
 * <p>id 6 (NR, «Not Rated») добавлен миграцией 016.
 */
@Getter
public enum AgeRating {
    ZERO_PLUS((short) 1, "0+"),
    SIX_PLUS((short) 2, "6+"),
    TWELVE_PLUS((short) 3, "12+"),
    SIXTEEN_PLUS((short) 4, "16+"),
    EIGHTEEN_PLUS((short) 5, "18+"),
    NOT_RATED((short) 6, "NR");

    private final short id;
    private final String code;

    AgeRating(short id, String code) {
        this.id = id;
        this.code = code;
    }

    public static AgeRating getById(short id) {
        for (AgeRating rating : values()) {
            if (rating.id == id) return rating;
        }
        throw new IllegalArgumentException("Unknown AgeRating id: " + id);
    }

    public static AgeRating getByCode(String code) {
        if (code == null) return null;
        String trimmed = code.trim();
        for (AgeRating rating : values()) {
            if (rating.code.equalsIgnoreCase(trimmed)) return rating;
        }
        throw new IllegalArgumentException("Unknown AgeRating code: " + code);
    }
}
