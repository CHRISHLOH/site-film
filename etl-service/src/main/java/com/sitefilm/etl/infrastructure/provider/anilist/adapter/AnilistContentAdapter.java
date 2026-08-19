package com.sitefilm.etl.infrastructure.provider.anilist.adapter;

import com.sitefilm.etl.application.ex.ContentValidationException;
import com.sitefilm.etl.domain.model.failed.EntityType;
import com.sitefilm.etl.domain.model.failed.FailedRecord;
import com.sitefilm.etl.domain.model.provider.AnilistMediaBundle;
import com.sitefilm.etl.domain.model.provider.AnilistPageResult;
import com.sitefilm.etl.domain.port.api.AnilistProviderPort;
import com.sitefilm.etl.domain.port.repository.FailedRecordRepositoryPort;
import com.sitefilm.etl.infrastructure.provider.anilist.client.RateLimitedAnilistClient;
import com.sitefilm.etl.infrastructure.provider.anilist.client.request.AnilistRequest;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.AniListResponse;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Data;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Media;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Page;
import com.sitefilm.etl.infrastructure.provider.anilist.mapper.AnilistMediaMapper;
import com.sitefilm.etl.infrastructure.provider.anilist.validator.AnilistMediaValidator;
import com.sitefilm.etl.infrastructure.provider.anilist.validator.ValidatedMedia;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Slf4j
@Component
public class AnilistContentAdapter implements AnilistProviderPort {

    private final RateLimitedAnilistClient client;
    private final AnilistMediaValidator validator;
    private final AnilistMediaMapper mapper;
    private final FailedRecordRepositoryPort failedRecordsRepository;

    public AnilistContentAdapter(RateLimitedAnilistClient client,
                                 AnilistMediaValidator validator,
                                 AnilistMediaMapper mapper,
                                 FailedRecordRepositoryPort failedRecordsRepository) {
        this.client = client;
        this.validator = validator;
        this.mapper = mapper;
        this.failedRecordsRepository = failedRecordsRepository;
    }

    @Override
    public AnilistPageResult fetchFirstPage(int page, int perPage) {
        AniListResponse response = client.getAnimePage(page, perPage);
        if (response != null && response.errors() != null && !response.errors().isEmpty()) {
            log.error("AniList phase 1 returned errors: {}", response.errors());
        }
        if (response == null || response.data() == null || response.data().page() == null) {
            return new AnilistPageResult(Collections.emptyList(), 1, page, 0);
        }
        Page pageData = response.data().page();
        List<AnilistMediaBundle> bundles = mapMediaList(pageData.media(), false);
        int lastPage = pageData.pageInfo() != null && pageData.pageInfo().lastPage() != null
                ? pageData.pageInfo().lastPage() : 1;
        int currentPage = pageData.pageInfo() != null && pageData.pageInfo().currentPage() != null
                ? pageData.pageInfo().currentPage() : page;
        int total = pageData.pageInfo() != null && pageData.pageInfo().total() != null
                ? pageData.pageInfo().total() : 0;
        return new AnilistPageResult(bundles, lastPage, currentPage, total);
    }

    @Override
    public List<AnilistMediaBundle> fetchConnectionsPage(int anilistPage,
                                                          int perPage,
                                                          int charsPage,
                                                          int staffPage,
                                                          boolean includeChars,
                                                          boolean includeStaff) {
        String query = AnilistRequest.buildPhase2Query(includeChars, includeStaff);
        AniListResponse response = client.postPageQuery(query, anilistPage, perPage, charsPage, staffPage);
        if (response != null && response.errors() != null && !response.errors().isEmpty()) {
            log.error("AniList phase 2 returned errors: {}", response.errors());
        }
        if (response == null || response.data() == null || response.data().page() == null) {
            return Collections.emptyList();
        }
        Page pageData = response.data().page();
        return mapMediaList(pageData.media(), true);
    }

    @Override
    public int countPages() {
        AniListResponse response = client.getAnimePage(1, 1);
        if (response == null || response.data() == null
                || response.data().page() == null
                || response.data().page().pageInfo() == null) {
            return 0;
        }
        Integer lastPage = response.data().page().pageInfo().lastPage();
        return lastPage != null ? lastPage : 0;
    }

    private List<AnilistMediaBundle> mapMediaList(List<Media> mediaList, boolean connectionsOnly) {
        if (mediaList == null || mediaList.isEmpty()) {
            return Collections.emptyList();
        }
        List<AnilistMediaBundle> bundles = new ArrayList<>(mediaList.size());
        for (Media media : mediaList) {
            try {
                ValidatedMedia validated = connectionsOnly
                        ? validator.validateConnectionsOnly(media)
                        : validator.validateResponseAndGet(media);
                AnilistMediaBundle bundle = connectionsOnly
                        ? mapper.mapConnectionsOnly(validated)
                        : mapper.mapToBundle(validated);
                bundles.add(bundle);
            } catch (ContentValidationException e) {
                log.warn("Валидация media не пройдена: {}", e.getMessage());
                saveFailure(media != null ? media.id() : null, e);
            }
        }
        return bundles;
    }

    private void saveFailure(Long externalId, RuntimeException e) {
        try {
            failedRecordsRepository.saveFailedRecord(
                    FailedRecord.forRequest(EntityType.CONTENT, externalId, e,
                            "{\"reason\":\"AniList media validation failed\"}"));
        } catch (RuntimeException ex) {
            log.error("Не удалось сохранить failed-record для media externalId={}", externalId, ex);
        }
    }
}
