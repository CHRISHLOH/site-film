package com.sitefilm.etl.infrastructure.provider.anilist.client.response;

import java.util.List;

public record CharacterEdge(
        String role,
        Character node,
        List<VoiceActor> voiceActors
) {
}
