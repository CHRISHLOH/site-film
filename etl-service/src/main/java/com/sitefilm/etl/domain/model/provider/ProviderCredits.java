package com.sitefilm.etl.domain.model.provider;

import java.util.List;

public record ProviderCredits(
        List<ProviderCast> cast,
        List<ProviderCrew> crew
) {
}