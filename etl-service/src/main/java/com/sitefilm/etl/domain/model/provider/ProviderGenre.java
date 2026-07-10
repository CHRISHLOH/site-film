package com.sitefilm.etl.domain.model.provider;

public record ProviderGenre(
        Integer externalId,
        String name,
        String language
) {
}