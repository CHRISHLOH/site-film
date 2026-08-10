package com.sitefilm.etl.application.strategies.context;

import com.sitefilm.etl.domain.model.provider.ProviderRole;

import java.util.List;
import java.util.Map;

public record SeriesExtras(
        Map<Long, Map<Long, List<ProviderRole>>> episodeRoles
) {}
