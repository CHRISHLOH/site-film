package com.sitefilm.etl.application.usecase;

import com.sitefilm.etl.application.mapper.anilist.AniListContentMapper;
import com.sitefilm.etl.application.mapper.anilist.AniListPersonMapper;
import com.sitefilm.etl.application.mapper.anilist.AnilistMappedContent;
import com.sitefilm.etl.application.mapper.anilist.AnilistMappedPersons;
import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.content.Content;
import com.sitefilm.etl.domain.model.content.SeriesDetails;
import com.sitefilm.etl.domain.model.content.enums.ContentType;
import com.sitefilm.etl.domain.model.enums.ExternalRefKind;
import com.sitefilm.etl.domain.model.provider.ConnectionCursors;
import com.sitefilm.etl.domain.model.ref.ContentRelation;
import com.sitefilm.etl.domain.port.repository.AnilistDictionaryPort;
import com.sitefilm.etl.domain.port.repository.ExternalRefRepositoryPort;
import com.sitefilm.etl.infrastructure.persistense.anilist.AniListPersistenceService;
import com.sitefilm.etl.infrastructure.provider.anilist.client.RateLimitedAnilistClient;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.AniListResponse;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Media;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Page;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.PageInfo;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.RelationEdge;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service
public class AnilistLoadUseCase {

    private static final int PER_PAGE = 50;

    private final RateLimitedAnilistClient anilistClient;
    private final AniListContentMapper contentMapper;
    private final AniListPersonMapper personMapper;
    private final AniListPersistenceService persistenceService;
    private final AnilistDictionaryPort dictionaryPort;
    private final ExternalRefRepositoryPort externalRefRepositoryPort;

    public AnilistLoadUseCase(RateLimitedAnilistClient anilistClient,
                              AniListContentMapper contentMapper,
                              AniListPersonMapper personMapper,
                              AniListPersistenceService persistenceService,
                              AnilistDictionaryPort dictionaryPort,
                              ExternalRefRepositoryPort externalRefRepositoryPort) {
        this.anilistClient = anilistClient;
        this.contentMapper = contentMapper;
        this.personMapper = personMapper;
        this.persistenceService = persistenceService;
        this.dictionaryPort = dictionaryPort;
        this.externalRefRepositoryPort = externalRefRepositoryPort;
    }

    public void loadAll() {
        int page = 1;
        List<RelationEdgeHolder> collectedEdges = new ArrayList<>();

        while (true) {
            AniListResponse response = anilistClient.getAnimePage(page, PER_PAGE);
            Page pageData = response.data().page();
            List<Media> media = pageData.media();
            if (media == null || media.isEmpty()) {
                break;
            }
            loadPage(page, media, collectedEdges);
            if (pageData.pageInfo() == null || !pageData.pageInfo().hasNextPage()) {
                break;
            }
            page++;
        }

        resolveAndSaveRelations(collectedEdges);
    }

    public void loadOne(int page) {
        AniListResponse response = anilistClient.getAnimePage(page, PER_PAGE);
        List<Media> media = response.data().page().media();
        List<RelationEdgeHolder> collectedEdges = new ArrayList<>();
        loadPage(page, media == null ? List.of() : media, collectedEdges);
        resolveAndSaveRelations(collectedEdges);
    }

    private void loadPage(int page, List<Media> media, List<RelationEdgeHolder> collectedEdges) {
        Map<Long, ConnectionCursors> pending = new LinkedHashMap<>();

        for (Media item : media) {
            AnilistMappedContent mappedContent = contentMapper.map(item);
            Long contentId = persistenceService.saveContent(mappedContent);

            Content content = mappedContent.content();
            if (content != null
                    && content.getContentType() == ContentType.SERIES
                    && content.getDetails() instanceof SeriesDetails seriesDetails) {
                persistenceService.saveSyntheticSeasonAndEpisodes(
                        contentId,
                        seriesDetails.numberOfEpisodes(),
                        seriesDetails.averageEpisodeDuration(),
                        seriesDetails.firstAirDate());
            }

            AnilistMappedPersons mappedPersons = personMapper.map(item);
            persistenceService.savePersons(mappedPersons, contentId);

            collectRelations(item, collectedEdges);

            ConnectionCursors cursors = initialCursors(item);
            if (cursors.hasMore()) {
                pending.put(item.id(), cursors);
            }
        }

        int charsPage = 2;
        int staffPage = 2;

        while (!pending.isEmpty()) {
            boolean includeChars = pending.values().stream()
                    .anyMatch(ConnectionCursors::charactersHasNext);
            boolean includeStaff = pending.values().stream()
                    .anyMatch(ConnectionCursors::staffHasNext);

            AniListResponse response = anilistClient.getConnectionsPage(
                    page, PER_PAGE, charsPage, staffPage, includeChars, includeStaff);
            List<Media> responseMedia = response.data().page().media();
            if (responseMedia == null || responseMedia.isEmpty()) {
                break;
            }

            for (Media item : responseMedia) {
                Long contentId = externalRefRepositoryPort.findEntityId(
                        Source.ANILIST, ExternalRefKind.ANILIST_MEDIA, item.id());
                if (contentId == null) {
                    continue;
                }
                AnilistMappedPersons mappedPersons = personMapper.map(item);
                persistenceService.savePersons(mappedPersons, contentId);
            }

            Map<Long, ConnectionCursors> nextPending = new LinkedHashMap<>();
            for (Media item : responseMedia) {
                ConnectionCursors cursors = phase2Cursors(item, includeChars, includeStaff);
                if (cursors.hasMore()) {
                    nextPending.put(item.id(), cursors);
                }
            }
            pending = nextPending;

            if (includeChars) {
                charsPage++;
            }
            if (includeStaff) {
                staffPage++;
            }
        }
    }

    private void collectRelations(Media media, List<RelationEdgeHolder> collectedEdges) {
        if (media.relations() == null || media.relations().edges() == null) {
            return;
        }
        for (RelationEdge edge : media.relations().edges()) {
            if (edge == null || edge.node() == null || edge.node().id() == null) {
                continue;
            }
            collectedEdges.add(new RelationEdgeHolder(
                    media.id(),
                    edge.relationType(),
                    edge.node().id()));
        }
    }

    private ConnectionCursors initialCursors(Media media) {
        PageInfo charsInfo = media.characters() == null ? null : media.characters().pageInfo();
        boolean charsHasNext = charsInfo != null && charsInfo.hasNextPage();
        int charsCurrentPage = charsInfo == null ? 0 : 1;
        int charsLastPage = charsInfo == null || charsInfo.lastPage() == null ? 0 : charsInfo.lastPage();

        PageInfo staffInfo = media.staff() == null ? null : media.staff().pageInfo();
        boolean staffHasNext = staffInfo != null && staffInfo.hasNextPage();
        int staffCurrentPage = staffInfo == null ? 0 : 1;
        int staffLastPage = staffInfo == null || staffInfo.lastPage() == null ? 0 : staffInfo.lastPage();

        return new ConnectionCursors(
                media.id(),
                charsCurrentPage,
                charsLastPage,
                charsHasNext,
                staffCurrentPage,
                staffLastPage,
                staffHasNext);
    }

    private ConnectionCursors phase2Cursors(Media media, boolean includeChars, boolean includeStaff) {
        int charsCurrentPage = 0;
        int charsLastPage = 0;
        boolean charsHasNext = false;
        if (includeChars) {
            PageInfo charsInfo = media.characters() == null ? null : media.characters().pageInfo();
            if (charsInfo != null) {
                charsCurrentPage = charsInfo.currentPage() == null ? 0 : charsInfo.currentPage();
                charsLastPage = charsInfo.lastPage() == null ? 0 : charsInfo.lastPage();
                charsHasNext = charsInfo.hasNextPage();
            }
        }

        int staffCurrentPage = 0;
        int staffLastPage = 0;
        boolean staffHasNext = false;
        if (includeStaff) {
            PageInfo staffInfo = media.staff() == null ? null : media.staff().pageInfo();
            if (staffInfo != null) {
                staffCurrentPage = staffInfo.currentPage() == null ? 0 : staffInfo.currentPage();
                staffLastPage = staffInfo.lastPage() == null ? 0 : staffInfo.lastPage();
                staffHasNext = staffInfo.hasNextPage();
            }
        }

        return new ConnectionCursors(
                media.id(),
                charsCurrentPage,
                charsLastPage,
                charsHasNext,
                staffCurrentPage,
                staffLastPage,
                staffHasNext);
    }

    private void resolveAndSaveRelations(List<RelationEdgeHolder> edges) {
        Set<ContentRelation> relations = new LinkedHashSet<>();

        for (RelationEdgeHolder edge : edges) {
            if (edge.fromMediaId() == null || edge.toMediaId() == null) {
                continue;
            }
            Long from = externalRefRepositoryPort.findEntityId(
                    Source.ANILIST, ExternalRefKind.ANILIST_MEDIA, edge.fromMediaId());
            Long to = externalRefRepositoryPort.findEntityId(
                    Source.ANILIST, ExternalRefKind.ANILIST_MEDIA, edge.toMediaId());
            Short typeId = dictionaryPort.relationTypeId(edge.relationType());

            if (from == null || to == null || typeId == null || from.equals(to)) {
                continue;
            }
            relations.add(new ContentRelation(from, to, typeId, Source.ANILIST.getId()));
        }

        persistenceService.saveRelations(new ArrayList<>(relations));
    }

    private record RelationEdgeHolder(Long fromMediaId, String relationType, Long toMediaId) {
    }
}
