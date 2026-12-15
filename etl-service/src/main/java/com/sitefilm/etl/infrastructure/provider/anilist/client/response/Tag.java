package com.sitefilm.etl.infrastructure.provider.anilist.client.response;

public record Tag(
        Long id,
        String name,
        Integer rank,
        boolean isMediaSpoiler
) {}
