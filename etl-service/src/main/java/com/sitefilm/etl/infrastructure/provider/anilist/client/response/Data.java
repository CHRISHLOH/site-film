package com.sitefilm.etl.infrastructure.provider.anilist.client.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record Data(
        @JsonProperty("Page") Page page
) {
}
