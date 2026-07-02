package org.sitefilm.contentservice.domain.enums;

import lombok.Getter;

@Getter
public enum Source {
    TMDB((short) 1),
    TMDB_SERIES((short) 2),
    ANILIST((short) 3);

    private final short value;

    Source(short value) {
        this.value = value;
    }

    public static Source fromValue(short value) {
        for (Source source : values()) {
            if (source.value == value) return source;
        }
        throw new IllegalArgumentException("Unknown Source value: " + value);
    }
}
