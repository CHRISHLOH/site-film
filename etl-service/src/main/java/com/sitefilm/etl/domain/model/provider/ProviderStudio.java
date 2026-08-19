package com.sitefilm.etl.domain.model.provider;

public record ProviderStudio(
        Long externalId,
        String name,
        boolean isMain
) {
}
