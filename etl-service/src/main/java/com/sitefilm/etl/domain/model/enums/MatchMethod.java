package com.sitefilm.etl.domain.model.enums;

import lombok.Getter;

import java.util.Arrays;

/**
 * Как была определена связь внешнего id с канонической записью
 * (content_source_links.match_method / person_source_links.match_method).
 */
@Getter
public enum MatchMethod {
    SEED((short) 1),              // перенос существующих данных при миграции
    CROSSWALK_DATASET((short) 2), // найдено в датасете типа Fribb/anime-lists
    EXACT_TITLE((short) 3),
    FUZZY_TITLE((short) 4),
    MANUAL((short) 5);

    private final short id;

    MatchMethod(short id) {
        this.id = id;
    }

    public static MatchMethod fromId(Short value) {
        return Arrays.stream(values())
                .filter(m -> m.id == value)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown MatchMethod id: " + value));
    }
}
