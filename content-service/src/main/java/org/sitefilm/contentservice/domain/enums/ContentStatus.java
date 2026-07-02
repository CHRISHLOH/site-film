package org.sitefilm.contentservice.domain.enums;

import lombok.Getter;

@Getter
public enum ContentStatus {
    RUMORED((short) 1),
    PLANNED((short) 2),
    IN_PRODUCTION((short) 3),
    POST_PRODUCTION((short) 4),
    RELEASED((short) 5),
    CANCELED((short) 6);

    private final short value;

    ContentStatus(short value) {
        this.value = value;
    }

    public static ContentStatus fromValue(short value) {
        for (ContentStatus status : values()) {
            if (status.value == value) return status;
        }
        throw new IllegalArgumentException("Unknown ContentStatus value: " + value);
    }
}
