package com.sitefilm.etl.application.usecase;

import com.sitefilm.etl.application.strategies.AnilistLoadStrategy;
import com.sitefilm.etl.application.strategies.context.AnilistLoadContext;
import com.sitefilm.etl.configuration.AnilistUrlProperties;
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
public class AnilistLoadUseCase {

    private final AnilistProviderPort anilistProvider;
    private final AnilistLoadStrategy strategy;
    private final AnilistConnectionPaginator paginator;
    private final int perPage;

    public AnilistLoadUseCase(AnilistProviderPort anilistProvider,
                              AnilistLoadStrategy strategy,
                              AnilistConnectionPaginator paginator,
                              AnilistUrlProperties properties) {
        this.anilistProvider = anilistProvider;
        this.strategy = strategy;
        this.paginator = paginator;
        this.perPage = properties.getPerPage();
    }

    public void loadAll() {
        int countPages = anilistProvider.countPages();
        log.info("AniList: всего страниц = {}", countPages);
        for (int page = 1; page <= countPages; page++) {
            try {
                loadPage(page);
            } catch (RuntimeException e) {
                log.error("AniList: ошибка загрузки страницы {}", page, e);
            }
        }
        log.info("AniList: загрузка завершена");
    }

    public void loadOne(int page) {
        loadPage(page);
    }

    private void loadPage(int anilistPage) {
        log.info("AniList: phase 1, страница {}", anilistPage);
        AnilistPageResult pageResult = anilistProvider.fetchFirstPage(anilistPage, perPage);
        List<AnilistMediaBundle> bundles = pageResult.bundles();
        if (bundles == null || bundles.isEmpty()) {
            log.warn("AniList: страница {} вернула пустой список media", anilistPage);
            return;
        }

        Map<Long, AnilistLoadContext> contextByAnimeId = new HashMap<>();
        for (AnilistMediaBundle bundle : bundles) {
            if (bundle == null || bundle.content() == null) continue;
            try {
                AnilistLoadContext ctx = strategy.executePhase1(bundle);
                if (ctx.savedContentId() != null) {
                    contextByAnimeId.put(bundle.content().externalId(), ctx);
                }
            } catch (RuntimeException e) {
                log.error("AniList: ошибка phase 1 для anime externalId={}",
                        bundle.content().externalId(), e);
            }
        }
        log.info("AniList: phase 1 завершён, обработано {} anime", contextByAnimeId.size());

        runPhase2(anilistPage, bundles, contextByAnimeId);
    }

    private void runPhase2(int anilistPage,
                           List<AnilistMediaBundle> phase1Bundles,
                           Map<Long, AnilistLoadContext> contextByAnimeId) {
        paginator.init(phase1Bundles);
        if (!paginator.hasMore()) {
            log.info("AniList: phase 2 не нужна для страницы {} (нет connections с hasNext)", anilistPage);
            return;
        }

        int iteration = 0;
        while (paginator.hasMore()) {
            iteration++;
            boolean includeChars = paginator.includeChars();
            boolean includeStaff = paginator.includeStaff();
            int charsPage = paginator.getCharsPage();
            int staffPage = paginator.getStaffPage();
            log.info("AniList: phase 2 итерация {}, charsPage={}, staffPage={}, includeChars={}, includeStaff={}",
                    iteration, charsPage, staffPage, includeChars, includeStaff);

            List<AnilistMediaBundle> connectionBundles;
            try {
                connectionBundles = anilistProvider.fetchConnectionsPage(
                        anilistPage, perPage, charsPage, staffPage, includeChars, includeStaff);
            } catch (RuntimeException e) {
                log.error("AniList: ошибка запроса phase 2, итерация {}", iteration, e);
                break;
            }

            if (connectionBundles == null || connectionBundles.isEmpty()) {
                log.warn("AniList: phase 2 вернул пустой ответ, завершаем");
                break;
            }

            for (AnilistMediaBundle bundle : connectionBundles) {
                if (bundle == null || bundle.cursors() == null) continue;
                Long animeId = bundle.cursors().animeId();
                AnilistLoadContext ctx = contextByAnimeId.get(animeId);
                if (ctx == null) {
                    log.debug("AniList: нет context для animeId={} (пропущен в phase 1)", animeId);
                    continue;
                }
                if (!isRelevantForBundle(bundle, includeChars, includeStaff)) {
                    continue;
                }
                try {
                    AnilistLoadContext updated = strategy.executeConnections(ctx, bundle);
                    contextByAnimeId.put(animeId, updated);
                } catch (RuntimeException e) {
                    log.error("AniList: ошибка phase 2 для animeId={}", animeId, e);
                }
            }

            paginator.applyResults(connectionBundles);
        }
        log.info("AniList: phase 2 завершён для страницы {} за {} итераций", anilistPage, iteration);
    }

    private boolean isRelevantForBundle(AnilistMediaBundle bundle,
                                        boolean includeChars,
                                        boolean includeStaff) {
        if (bundle.cursors() == null) return false;
        if (includeChars && bundle.characterEdges() != null && !bundle.characterEdges().isEmpty()) {
            return true;
        }
        if (includeStaff && bundle.staffEdges() != null && !bundle.staffEdges().isEmpty()) {
            return true;
        }
        return false;
    }
}
