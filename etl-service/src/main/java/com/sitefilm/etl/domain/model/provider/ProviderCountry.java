package com.sitefilm.etl.domain.model.provider;

import java.util.Map;

public record ProviderCountry(
        String iso3166,
        Map<String, String> translations
) {
}