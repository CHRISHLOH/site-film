package com.sitefilm.etl.application.usecase;

import com.sitefilm.etl.application.strategies.anilist.AnilistLoadStrategy;
import com.sitefilm.etl.application.strategies.context.AnilistLoadContext;
import com.sitefilm.etl.domain.model.provider.AnilistMediaBundle;
import com.sitefilm.etl.domain.model.provider.AnilistPageResult;
import com.sitefilm.etl.domain.port.api.AnilistProviderPort;
import com.sitefilm.etl.infrastructure.provider.anilist.paginator.AnilistConnectionPaginator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class AnilistLoadOrchestrator {
    private final AnilistProviderPort anilistProvider;
    private final AnilistLoadStrategy strategy;
    private final AnilistConnectionPaginator paginator;
    private final int perPage;

    public AnilistLoadOrchestrator(AnilistProviderPort anilistProvider,
                                   AnilistLoadStrategy strategy, AnilistConnectionPaginator paginator, int perPage) {
        this.anilistProvider = anilistProvider;
        this.strategy = strategy;
        this.paginator = paginator;
        this.perPage = perPage;
    }

    public void loadPage(int page) {
        log.info("AniList: phase 1, страница {}", page);
        AnilistPageResult pageResult = anilistProvider.fetchFirstPage(page, perPage);
        List<AnilistMediaBundle> bundles = pageResult.bundles();
        if (bundles == null || bundles.isEmpty()) {
            log.warn("AniList: страница {} вернула пустой список media", page);
            return;
        }
        Map<Long, AnilistLoadContext> contextByAnimeId = new HashMap<>();
        for (AnilistMediaBundle bundle : bundles) {
            if (bundle.content() == null) continue;
            try {
                AnilistLoadContext ctx = strategy.loadPage(bundle);
                if (ctx.savedContentId() != null) {
                    contextByAnimeId.put(bundle.content().externalId(), ctx);
                }
            } catch (RuntimeException e) {
                log.error("AniList: ошибка phase 1 для anime externalId={}",
                        bundle.content().externalId(), e);
            }
        }
        log.info("AniList: phase 1 завершён, обработано {} anime", contextByAnimeId.size());
    }
}
