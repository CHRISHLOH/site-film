package com.sitefilm.etl.infrastructure.provider.anilist.client.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CharacterName(
        String full,
        @JsonProperty("native") String nativeName
) {
}
