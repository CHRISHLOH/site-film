package com.sitefilm.etl.domain.model.provider;

public record ProviderCrew(
        Long externalId,
        String department,
        String job
) {
}