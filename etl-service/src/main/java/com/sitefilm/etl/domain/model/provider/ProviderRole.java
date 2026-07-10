package com.sitefilm.etl.domain.model.provider;

import com.sitefilm.etl.domain.model.enums.MovieRoleType;

public record ProviderRole(
        Long externalId,
        MovieRoleType type,
        Short order,
        String character,
        Short careerId
) {
}