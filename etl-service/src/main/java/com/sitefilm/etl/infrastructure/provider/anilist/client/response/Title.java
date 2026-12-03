package com.sitefilm.etl.infrastructure.provider.anilist.client.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record Title(
        String romaji,
        String english,
        @JsonProperty("native") String nativeName
) {
}
