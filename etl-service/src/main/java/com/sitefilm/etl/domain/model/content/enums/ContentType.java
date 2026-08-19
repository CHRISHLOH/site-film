package com.sitefilm.etl.domain.model.content.enums;

import lombok.Getter;

@Getter
public enum ContentType {
    MOVIE((short) 1, "Movie"),
    SERIES((short) 2, "Series"),
    ANIME((short) 3, "Anime");

    private final Short contentTypeId;
    private final String contentTypeName;

    ContentType(Short contentTypeId, String contentTypeName) {
        this.contentTypeId = contentTypeId;
        this.contentTypeName = contentTypeName;
    }

    public static ContentType typeOf(Short contentTypeId) {
        for (ContentType type : values()) {
            if (type.contentTypeId.equals(contentTypeId)) {
                return type;
            }
        }
        throw new RuntimeException();
    }
}
