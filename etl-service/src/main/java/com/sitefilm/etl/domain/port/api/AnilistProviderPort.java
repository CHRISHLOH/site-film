package com.sitefilm.etl.domain.port.api;

import com.sitefilm.etl.domain.model.provider.AnilistMediaBundle;
import com.sitefilm.etl.domain.model.provider.AnilistPageResult;

import java.util.List;

public interface AnilistProviderPort {
    AnilistPageResult fetchFirstPage(int page, int perPage);

    List<AnilistMediaBundle> fetchConnectionsPage(int anilistPage,
                                                   int perPage,
                                                   int charsPage,
                                                   int staffPage,
                                                   boolean includeChars,
                                                   boolean includeStaff);

    int countPages();
}
