package com.sitefilm.etl.infrastructure.provider.anilist.client.response;

public record CoverImage(
        String extraLarge,
        String large,
        String medium,
        String color
) {
}