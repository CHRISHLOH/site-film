package com.sitefilm.etl.domain.model.provider.anilist;

public record TagAnilistProvider(
        Long externalId,
        String name,
        String description
) {
}
