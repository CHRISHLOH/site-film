package com.sitefilm.etl.infrastructure.provider.anilist.client.response;

import java.util.List;

public record Characters(
        PageInfo pageInfo,
        List<CharacterEdge> edges
) {
}
