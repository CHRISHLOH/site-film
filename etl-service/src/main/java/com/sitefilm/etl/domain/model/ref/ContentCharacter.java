package com.sitefilm.etl.domain.model.ref;

public record ContentCharacter(
        Long contentId,
        Long characterId,
        String role
) {
}
