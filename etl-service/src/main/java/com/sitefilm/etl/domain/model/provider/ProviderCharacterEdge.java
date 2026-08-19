package com.sitefilm.etl.domain.model.provider;

import java.util.List;

public record ProviderCharacterEdge(
        ProviderCharacter character,
        String role,
        List<Long> voiceActorExternalIds
) {
}
