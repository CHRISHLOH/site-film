package com.sitefilm.etl.domain.model.provider;

public record ProviderLanguage(
        String iso639,
        String englishName,
        String name
) {
}