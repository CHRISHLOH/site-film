package com.sitefilm.etl.domain.model.enums;

import lombok.Getter;

/**
 * Тип справочника в таблице content_service.dictionary_external_mappings (колонка entity_type).
 * Определяет, в какую каноническую таблицу указывает canonical_id.
 *
 * <p>Значения зафиксированы в db.changelog-006.sql и меняться не должны.
 */
@Getter
public enum DictionaryType {
    GENRE((short) 1),
    CAREER((short) 2),
    COUNTRY((short) 3),
    LANGUAGE((short) 4),
    AGE_RATING((short) 5),
    TAG((short) 6),
    CONTENT_STATUS((short) 7),
    MEDIA_FORMAT((short) 8),
    RELATION_TYPE((short) 9);

    private final short value;

    DictionaryType(short value) {
        this.value = value;
    }

    public static DictionaryType fromValue(short value) {
        for (DictionaryType type : values()) {
            if (type.value == value) return type;
        }
        throw new IllegalArgumentException("Unknown DictionaryType value: " + value);
    }
}
