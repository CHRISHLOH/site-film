package com.sitefilm.etl.infrastructure.provider.anilist.client.response;

public record RelatedMedia(
        Long id,
        String type,
        String format,
        Title title
) {
}
