package com.sitefilm.etl.domain.model.provider.anilist;

public record ExternalLinkSourcesProvider(
        Long externalId,
        String site,
        LinkType linkType,
        String url,
        String iconUrl
) {
}
