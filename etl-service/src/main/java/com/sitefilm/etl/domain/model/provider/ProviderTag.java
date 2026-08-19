package com.sitefilm.etl.domain.model.provider;

public record ProviderTag(
        Long externalId,
        String name,
        Short rank,
        boolean isSpoiler
) {
}
