package com.sitefilm.etl.domain.model.provider;

import java.util.List;

public record AnilistPageResult(
        List<AnilistMediaBundle> bundles,
        int lastPage,
        int currentPage,
        int total
) {
}
