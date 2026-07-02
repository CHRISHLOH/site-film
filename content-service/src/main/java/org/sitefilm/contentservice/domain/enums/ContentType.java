package org.sitefilm.contentservice.domain.enums;

import lombok.Getter;

@Getter
public enum ContentType {
    MOVIE((short) 1),
    SERIES((short) 2),
    ANIME((short) 3);

    private final short value;

    ContentType(short value) {
        this.value = value;
    }

    public static ContentType fromValue(short value) {
        for (ContentType type : values()) {
            if (type.value == value) return type;
        }
        throw new IllegalArgumentException("Unknown ContentType value: " + value);
    }
}
