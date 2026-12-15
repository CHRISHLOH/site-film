package com.sitefilm.etl.infrastructure.provider.anilist.client.response;

import java.util.List;

public record Page(
        PageInfo pageInfo,
        List<Media> media
) {
}
