package com.sitefilm.etl.infrastructure.provider.anilist.client.response;

public record StaffMember(
        Long id,
        CharacterName name,
        CharacterImage image
) {
}
