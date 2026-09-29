package com.sitefilm.etl.domain.model.provider.anilist;

import lombok.Getter;

import java.util.Arrays;
import java.util.Optional;

@Getter
public enum LinkType {
    INFO("INFO"),
    STREAMING("STREAMING"),
    SOCIAL("SOCIAL"),
    UNKNOWN("UNKNOWN");

    private final String type;

    LinkType(String type) {
        this.type = type;
    }

    public static LinkType fromType(String type) {
        return Optional.ofNullable(type)
                .flatMap(value -> Arrays.stream(values())
                        .filter(linkType -> linkType.type.equalsIgnoreCase(value))
                        .findFirst())
                .orElse(UNKNOWN);
    }
}