package com.sitefilm.etl.domain.model.provider.anilist;

import lombok.Getter;

@Getter
public enum LinkType {
    INFO("INFO"),
    STREAMING("STREAMING"),
    SOCIAL("SOCIAL");

    private final String type;

    LinkType(String type) {
        this.type = type;
    }
}
