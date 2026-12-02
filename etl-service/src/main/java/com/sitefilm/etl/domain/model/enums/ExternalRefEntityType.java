package com.sitefilm.etl.domain.model.enums;

import lombok.Getter;

/**
 * Тип нашей сущности в таблице content_service.external_ref (колонка entity_type).
 *
 * <p>Значения зафиксированы в db.changelog-010.sql и меняться не должны.
 * Не путать с {@link com.sitefilm.etl.domain.model.failed.EntityType} — тот про стадии ETL,
 * и с {@link DictionaryType} — тот про справочники в dictionary_external_mappings.
 */
@Getter
public enum ExternalRefEntityType {
    CONTENT((short) 1),
    PERSON((short) 2),
    COLLECTION((short) 3),
    FRANCHISE((short) 4),
    SEASON((short) 5),
    EPISODE((short) 6);

    private final short value;

    ExternalRefEntityType(short value) {
        this.value = value;
    }

    public static ExternalRefEntityType fromValue(short value) {
        for (ExternalRefEntityType type : values()) {
            if (type.value == value) return type;
        }
        throw new IllegalArgumentException("Unknown ExternalRefEntityType value: " + value);
    }
}
