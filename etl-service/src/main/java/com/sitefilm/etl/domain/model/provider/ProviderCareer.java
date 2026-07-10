package com.sitefilm.etl.domain.model.provider;

import com.sitefilm.etl.domain.model.person.CareerType;

import java.util.Map;

public record ProviderCareer(
        CareerType type,
        Map<String, String> translations
) {
}