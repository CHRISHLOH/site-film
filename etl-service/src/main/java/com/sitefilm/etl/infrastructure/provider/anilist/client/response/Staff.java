package com.sitefilm.etl.infrastructure.provider.anilist.client.response;

import java.util.List;

public record Staff(
        PageInfo pageInfo,
        List<StaffEdge> edges
) {
}