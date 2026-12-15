package com.sitefilm.etl.application.mapper.anilist;

import com.sitefilm.etl.domain.model.enums.ContentRoleType;

/**
 * Роль персоны AniList для связи content_persons: должность, персонаж и язык озвучки.
 */
public record AnilistPersonRole(
        Long personExternalId,
        Short careerId,
        String characterName,
        Short languageId,
        ContentRoleType type,
        Short order
) {
}
