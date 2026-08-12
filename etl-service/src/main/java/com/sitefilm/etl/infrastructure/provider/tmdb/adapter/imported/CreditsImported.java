package com.sitefilm.etl.infrastructure.provider.tmdb.adapter.imported;

import com.sitefilm.etl.domain.model.provider.ProviderCast;
import com.sitefilm.etl.domain.model.provider.ProviderCrew;

import java.util.List;

public record CreditsImported(
        List<ProviderCast> cast,
        List<ProviderCrew> crew
) {
}
