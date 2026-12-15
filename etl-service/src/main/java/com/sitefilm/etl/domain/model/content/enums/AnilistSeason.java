package com.sitefilm.etl.domain.model.content.enums;

import lombok.Getter;

/**
 * Канонический сезон показа аниме.
 *
 * <p>Значения соответствуют content_service.anime_details.release_season
 * (миграция 019: 1 = WINTER, 2 = SPRING, 3 = SUMMER, 4 = FALL) и
 * AniList MediaSeason.
 */
@Getter
public enum AnilistSeason {
    WINTER((short) 1),
    SPRING((short) 2),
    SUMMER((short) 3),
    FALL((short) 4);

    private final short id;

    AnilistSeason(short id) {
        this.id = id;
    }

    /**
     * Приводит значение AniList MediaSeason к канону.
     * null и неизвестное значение дают null.
     */
    public static AnilistSeason fromAnilist(String season) {
        if (season == null) return null;
        String trimmed = season.trim();
        for (AnilistSeason value : values()) {
            if (value.name().equalsIgnoreCase(trimmed)) return value;
        }
        return null;
    }
}
