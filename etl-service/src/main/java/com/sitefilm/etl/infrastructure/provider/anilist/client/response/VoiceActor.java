package com.sitefilm.etl.infrastructure.provider.anilist.client.response;

public record VoiceActor(
        Long id,
        CharacterName name,
        CharacterImage image
) {
}