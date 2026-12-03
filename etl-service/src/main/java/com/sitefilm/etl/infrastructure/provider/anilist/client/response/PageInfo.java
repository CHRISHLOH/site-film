package com.sitefilm.etl.infrastructure.provider.anilist.client.response;

public record PageInfo(
        boolean hasNextPage,
        Integer currentPage,
        Integer lastPage,
        Integer perPage,
        Integer total
) {
}
