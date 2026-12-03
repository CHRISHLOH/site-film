package com.sitefilm.etl.infrastructure.provider.anilist.client.response;

import java.util.List;

public record AnilistDictionariesResponse(Data data) {

    public record Data(
            List<String> genres,
            List<Tag> tags,
            List<ExternalLinkSource> externalLinkSources,
            EnumValues mediaTypes,
            EnumValues mediaFormats,
            EnumValues mediaStatuses,
            EnumValues mediaSeasons,
            EnumValues mediaSources,
            EnumValues mediaRelations,
            EnumValues characterRoles
    ) {
    }

    public record Tag(
            Long id,
            String name,
            String description,
            String category,
            boolean isGeneralSpoiler,
            boolean isAdult
    ) {
    }

    public record ExternalLinkSource(
            Long id,
            String site,
            String type,
            String url,
            String language,
            String color,
            String icon
    ) {
    }

    public record EnumValues(List<EnumValue> enumValues) {
    }

    public record EnumValue(String name, String description) {
    }
}