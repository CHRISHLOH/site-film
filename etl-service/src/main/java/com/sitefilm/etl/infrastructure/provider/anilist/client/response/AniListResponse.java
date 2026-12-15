package com.sitefilm.etl.infrastructure.provider.anilist.client.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record AniListResponse(
        Data data,
        @JsonProperty("errors") List<GraphQlError> errors
) {
    public record GraphQlError(String message) {
    }
}
