package com.sitefilm.etl.infrastructure.provider.anilist.client.response;

public record RelationEdge(
        String relationType,
        RelatedMedia node
) {
}
