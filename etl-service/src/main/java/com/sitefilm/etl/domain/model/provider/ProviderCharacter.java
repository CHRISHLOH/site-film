package com.sitefilm.etl.domain.model.provider;

public record ProviderCharacter(
        Long externalId,
        String originalName,
        String nativeName,
        String imageUrl,
        String description
) {
}
