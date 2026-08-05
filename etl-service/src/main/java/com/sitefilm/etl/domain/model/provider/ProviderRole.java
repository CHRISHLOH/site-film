package com.sitefilm.etl.domain.model.provider;

import com.sitefilm.etl.domain.model.enums.ContentRoleType;

public record ProviderRole(
        Long externalId,
        ContentRoleType type,
        Short order,
        String character,
        Short careerId,
        boolean guest
) {
}