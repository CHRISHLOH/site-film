package com.sitefilm.etl.domain.model.provider;

public record ProviderCast(
        Long externalId,
        String character,
        Short order
) {
}