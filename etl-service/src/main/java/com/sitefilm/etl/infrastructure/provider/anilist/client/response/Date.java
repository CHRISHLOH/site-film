package com.sitefilm.etl.infrastructure.provider.anilist.client.response;

public record Date(
        Integer year,
        Integer month,
        Integer day
) {
}
