package com.sitefilm.etl.infrastructure.provider.anilist.client.response;

public record Character(
        Long id,
        CharacterName name,
        CharacterImage image
) {
}
