package com.sitefilm.etl.infrastructure.provider.anilist.client.response;

public record StudioEdge(
        boolean isMain,
        Studio node
) {
}
