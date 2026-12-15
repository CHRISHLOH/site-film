package com.sitefilm.etl.application.usecase;

import com.sitefilm.etl.application.mapper.anilist.AniListContentMapper;
import com.sitefilm.etl.application.mapper.anilist.AniListPersonMapper;
import com.sitefilm.etl.application.mapper.anilist.AnilistMappedContent;
import com.sitefilm.etl.application.mapper.anilist.AnilistMappedPersons;
import com.sitefilm.etl.application.mapper.anilist.AnilistPersonRole;
import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.content.Content;
import com.sitefilm.etl.domain.model.content.SeriesDetails;
import com.sitefilm.etl.domain.model.content.enums.ContentType;
import com.sitefilm.etl.domain.model.enums.ContentRoleType;
import com.sitefilm.etl.domain.model.enums.ExternalRefKind;
import com.sitefilm.etl.domain.model.ref.ContentRelation;
import com.sitefilm.etl.domain.model.ref.ContentTag;
import com.sitefilm.etl.domain.port.repository.AnilistDictionaryPort;
import com.sitefilm.etl.domain.port.repository.ExternalRefRepositoryPort;
import com.sitefilm.etl.infrastructure.persistense.anilist.AniListPersistenceService;
import com.sitefilm.etl.infrastructure.provider.anilist.client.RateLimitedAnilistClient;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.AniListResponse;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Characters;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Data;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Media;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Page;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.PageInfo;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.RelatedMedia;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.RelationEdge;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Relations;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Staff;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnilistLoadUseCaseTest {

    @Mock
    private RateLimitedAnilistClient anilistClient;

    @Mock
    private AniListContentMapper contentMapper;

    @Mock
    private AniListPersonMapper personMapper;

    @Mock
    private AniListPersistenceService persistenceService;

    @Mock
    private AnilistDictionaryPort dictionaryPort;

    @Mock
    private ExternalRefRepositoryPort externalRefRepositoryPort;

    private AnilistLoadUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new AnilistLoadUseCase(
                anilistClient,
                contentMapper,
                personMapper,
                persistenceService,
                dictionaryPort,
                externalRefRepositoryPort);
    }

    @Test
    void loadOnePhase1SavesContentAndPersonsForEachMedia() {
        Media serial = media(1L, 12, "TV", null, null, null);
        Media movie = media(2L, null, "MOVIE", null, null, null);
        AniListResponse response = response(pageInfo(false, 1, 1), List.of(serial, movie));

        AnilistMappedContent mappedSerial = mappedContentWithTag((short) 1);
        AnilistMappedContent mappedMovie = mappedContentWithTag((short) 2);
        AnilistMappedPersons personsSerial = mappedPersonsWithRole(1L);
        AnilistMappedPersons personsMovie = mappedPersonsWithRole(2L);

        when(anilistClient.getAnimePage(1, 50)).thenReturn(response);
        when(contentMapper.map(serial)).thenReturn(mappedSerial);
        when(contentMapper.map(movie)).thenReturn(mappedMovie);
        when(personMapper.map(serial)).thenReturn(personsSerial);
        when(personMapper.map(movie)).thenReturn(personsMovie);
        when(persistenceService.saveContent(mappedSerial)).thenReturn(100L);
        when(persistenceService.saveContent(mappedMovie)).thenReturn(200L);

        useCase.loadOne(1);

        verify(contentMapper).map(serial);
        verify(contentMapper).map(movie);
        verify(persistenceService).saveContent(mappedSerial);
        verify(persistenceService).saveContent(mappedMovie);
        verify(persistenceService).savePersons(personsSerial, 100L);
        verify(persistenceService).savePersons(personsMovie, 200L);
        verify(persistenceService).saveRelations(List.of());
        verify(anilistClient, never()).getConnectionsPage(
                anyInt(), anyInt(), anyInt(), anyInt(), anyBoolean(), anyBoolean());
        verifyNoInteractions(externalRefRepositoryPort, dictionaryPort);
    }

    @Test
    void loadOneResolvesRelationsAndSkipsUnknownEndpoint() {
        Media media = media(1L, 12, "TV", null, null,
                relations(edge("PREQUEL", 2L), edge("SEQUEL", 999L)));
        when(anilistClient.getAnimePage(1, 50)).thenReturn(response(pageInfo(false, 1, 1), List.of(media)));

        AnilistMappedContent mappedContent = mappedContentWithTag((short) 1);
        AnilistMappedPersons mappedPersons = mappedPersonsWithRole(1L);
        when(contentMapper.map(media)).thenReturn(mappedContent);
        when(personMapper.map(media)).thenReturn(mappedPersons);
        when(persistenceService.saveContent(mappedContent)).thenReturn(100L);

        when(externalRefRepositoryPort.findEntityId(Source.ANILIST, ExternalRefKind.ANILIST_MEDIA, 1L))
                .thenReturn(100L);
        when(externalRefRepositoryPort.findEntityId(Source.ANILIST, ExternalRefKind.ANILIST_MEDIA, 2L))
                .thenReturn(200L);
        when(externalRefRepositoryPort.findEntityId(Source.ANILIST, ExternalRefKind.ANILIST_MEDIA, 999L))
                .thenReturn(null);
        when(dictionaryPort.relationTypeId("PREQUEL")).thenReturn((short) 5);
        when(dictionaryPort.relationTypeId("SEQUEL")).thenReturn((short) 6);

        useCase.loadOne(1);

        ArgumentCaptor<List<ContentRelation>> relationsCaptor = ArgumentCaptor.forClass(List.class);
        verify(persistenceService).saveRelations(relationsCaptor.capture());
        assertThat(relationsCaptor.getValue()).containsExactly(
                new ContentRelation(100L, 200L, (short) 5, Source.ANILIST.getId()));
    }

    @Test
    void loadOnePhase2FetchesConnectionsAndSavesPersonsUntilExhausted() {
        Media phase1Media = media(1L, 12, "TV",
                characters(pageInfo(true, 1, 2)), null, null);
        Media phase2Media = media(1L, 12, "TV",
                characters(pageInfo(false, 2, 2)), null, null);

        when(anilistClient.getAnimePage(1, 50))
                .thenReturn(response(pageInfo(false, 1, 1), List.of(phase1Media)));
        when(anilistClient.getConnectionsPage(1, 50, 2, 2, true, false))
                .thenReturn(response(pageInfo(false, 1, 1), List.of(phase2Media)));

        AnilistMappedContent mappedContent = mappedContentWithTag((short) 1);
        AnilistMappedPersons phase1Persons = mappedPersonsWithRole(1L);
        AnilistMappedPersons phase2Persons = mappedPersonsWithRole(2L);
        when(contentMapper.map(phase1Media)).thenReturn(mappedContent);
        when(personMapper.map(phase1Media)).thenReturn(phase1Persons);
        when(personMapper.map(phase2Media)).thenReturn(phase2Persons);
        when(persistenceService.saveContent(mappedContent)).thenReturn(100L);
        when(externalRefRepositoryPort.findEntityId(Source.ANILIST, ExternalRefKind.ANILIST_MEDIA, 1L))
                .thenReturn(100L);

        useCase.loadOne(1);

        verify(anilistClient, times(1)).getConnectionsPage(1, 50, 2, 2, true, false);
        verify(personMapper).map(phase2Media);
        verify(persistenceService).savePersons(phase1Persons, 100L);
        verify(persistenceService).savePersons(phase2Persons, 100L);
        verify(persistenceService, times(1)).saveContent(mappedContent);
        verify(contentMapper, never()).map(phase2Media);
    }

    @Test
    void loadOnePhase2DisablesCharsWhenOnlyStaffHasMore() {
        Media phase1Media = media(1L, 12, "TV",
                characters(pageInfo(true, 1, 2)),
                staff(pageInfo(true, 1, 3)),
                null);
        Media phase2First = media(1L, 12, "TV",
                characters(pageInfo(false, 2, 2)),
                staff(pageInfo(true, 2, 3)),
                null);
        Media phase2Second = media(1L, 12, "TV",
                null,
                staff(pageInfo(false, 3, 3)),
                null);

        when(anilistClient.getAnimePage(1, 50))
                .thenReturn(response(pageInfo(false, 1, 1), List.of(phase1Media)));
        when(anilistClient.getConnectionsPage(1, 50, 2, 2, true, true))
                .thenReturn(response(pageInfo(false, 1, 1), List.of(phase2First)));
        when(anilistClient.getConnectionsPage(1, 50, 3, 3, false, true))
                .thenReturn(response(pageInfo(false, 1, 1), List.of(phase2Second)));

        AnilistMappedContent mappedContent = mappedContentWithTag((short) 1);
        AnilistMappedPersons phase1Persons = mappedPersonsWithRole(1L);
        AnilistMappedPersons firstPersons = mappedPersonsWithRole(2L);
        AnilistMappedPersons secondPersons = mappedPersonsWithRole(3L);
        when(contentMapper.map(phase1Media)).thenReturn(mappedContent);
        when(personMapper.map(phase1Media)).thenReturn(phase1Persons);
        when(personMapper.map(phase2First)).thenReturn(firstPersons);
        when(personMapper.map(phase2Second)).thenReturn(secondPersons);
        when(persistenceService.saveContent(mappedContent)).thenReturn(100L);
        when(externalRefRepositoryPort.findEntityId(Source.ANILIST, ExternalRefKind.ANILIST_MEDIA, 1L))
                .thenReturn(100L);

        useCase.loadOne(1);

        verify(anilistClient).getConnectionsPage(1, 50, 2, 2, true, true);
        verify(anilistClient).getConnectionsPage(1, 50, 3, 3, false, true);
        verify(anilistClient, times(2)).getConnectionsPage(
                anyInt(), anyInt(), anyInt(), anyInt(), anyBoolean(), anyBoolean());
        verify(persistenceService).savePersons(phase1Persons, 100L);
        verify(persistenceService).savePersons(firstPersons, 100L);
        verify(persistenceService).savePersons(secondPersons, 100L);
    }

    @Test
    void loadAllProcessesTwoPagesAndResolvesRelationsAfterAllPages() {
        Media first = media(1L, 12, "TV", null, null, relations(edge("PREQUEL", 2L)));
        Media second = media(2L, 12, "TV", null, null, null);

        when(anilistClient.getAnimePage(1, 50))
                .thenReturn(response(pageInfo(true, 1, 2), List.of(first)));
        when(anilistClient.getAnimePage(2, 50))
                .thenReturn(response(pageInfo(false, 2, 2), List.of(second)));

        AnilistMappedContent mappedFirst = mappedContentWithTag((short) 1);
        AnilistMappedContent mappedSecond = mappedContentWithTag((short) 2);
        AnilistMappedPersons firstPersons = mappedPersonsWithRole(1L);
        AnilistMappedPersons secondPersons = mappedPersonsWithRole(2L);
        when(contentMapper.map(first)).thenReturn(mappedFirst);
        when(contentMapper.map(second)).thenReturn(mappedSecond);
        when(personMapper.map(first)).thenReturn(firstPersons);
        when(personMapper.map(second)).thenReturn(secondPersons);
        when(persistenceService.saveContent(mappedFirst)).thenReturn(100L);
        when(persistenceService.saveContent(mappedSecond)).thenReturn(200L);

        when(externalRefRepositoryPort.findEntityId(Source.ANILIST, ExternalRefKind.ANILIST_MEDIA, 1L))
                .thenReturn(100L);
        when(externalRefRepositoryPort.findEntityId(Source.ANILIST, ExternalRefKind.ANILIST_MEDIA, 2L))
                .thenReturn(200L);
        when(dictionaryPort.relationTypeId("PREQUEL")).thenReturn((short) 5);

        useCase.loadAll();

        verify(anilistClient).getAnimePage(1, 50);
        verify(anilistClient).getAnimePage(2, 50);
        verify(persistenceService).savePersons(firstPersons, 100L);
        verify(persistenceService).savePersons(secondPersons, 200L);

        ArgumentCaptor<List<ContentRelation>> relationsCaptor = ArgumentCaptor.forClass(List.class);
        verify(persistenceService).saveRelations(relationsCaptor.capture());
        assertThat(relationsCaptor.getValue()).containsExactly(
                new ContentRelation(100L, 200L, (short) 5, Source.ANILIST.getId()));

        InOrder order = inOrder(persistenceService);
        order.verify(persistenceService).saveContent(mappedFirst);
        order.verify(persistenceService).saveContent(mappedSecond);
        order.verify(persistenceService).saveRelations(anyList());
    }

    @Test
    void relationsFilterSelfNullTypeAndDuplicates() {
        Media media = media(1L, 12, "TV", null, null, relations(
                edge("PREQUEL", 2L),
                edge("PREQUEL", 2L),
                edge("SEQUEL", 3L),
                edge("SEQUEL", 1L),
                edge("UNKNOWN", 2L),
                edge("PREQUEL", 999L)));

        when(anilistClient.getAnimePage(1, 50)).thenReturn(response(pageInfo(false, 1, 1), List.of(media)));

        AnilistMappedContent mappedContent = mappedContentWithTag((short) 1);
        AnilistMappedPersons mappedPersons = mappedPersonsWithRole(1L);
        when(contentMapper.map(media)).thenReturn(mappedContent);
        when(personMapper.map(media)).thenReturn(mappedPersons);
        when(persistenceService.saveContent(mappedContent)).thenReturn(100L);

        when(externalRefRepositoryPort.findEntityId(Source.ANILIST, ExternalRefKind.ANILIST_MEDIA, 1L))
                .thenReturn(100L);
        when(externalRefRepositoryPort.findEntityId(Source.ANILIST, ExternalRefKind.ANILIST_MEDIA, 2L))
                .thenReturn(200L);
        when(externalRefRepositoryPort.findEntityId(Source.ANILIST, ExternalRefKind.ANILIST_MEDIA, 3L))
                .thenReturn(300L);
        when(externalRefRepositoryPort.findEntityId(Source.ANILIST, ExternalRefKind.ANILIST_MEDIA, 999L))
                .thenReturn(null);
        when(dictionaryPort.relationTypeId("PREQUEL")).thenReturn((short) 5);
        when(dictionaryPort.relationTypeId("SEQUEL")).thenReturn((short) 6);
        when(dictionaryPort.relationTypeId("UNKNOWN")).thenReturn(null);

        useCase.loadOne(1);

        ArgumentCaptor<List<ContentRelation>> relationsCaptor = ArgumentCaptor.forClass(List.class);
        verify(persistenceService).saveRelations(relationsCaptor.capture());
        assertThat(relationsCaptor.getValue()).containsExactlyInAnyOrder(
                new ContentRelation(100L, 200L, (short) 5, Source.ANILIST.getId()),
                new ContentRelation(100L, 300L, (short) 6, Source.ANILIST.getId()));
    }

    @Test
    void loadOnePhase1CreatesSyntheticSeasonForSeries() {
        Media serial = media(1L, 12, "TV", null, null, null);
        LocalDate firstAirDate = LocalDate.of(2024, 1, 5);
        AnilistMappedContent mappedSerial = mappedContentWithDetails(
                ContentType.SERIES, new SeriesDetails(null, 12, firstAirDate, null, null, 24, List.of()));
        AnilistMappedPersons personsSerial = mappedPersonsWithRole(1L);

        when(anilistClient.getAnimePage(1, 50)).thenReturn(response(pageInfo(false, 1, 1), List.of(serial)));
        when(contentMapper.map(serial)).thenReturn(mappedSerial);
        when(personMapper.map(serial)).thenReturn(personsSerial);
        when(persistenceService.saveContent(mappedSerial)).thenReturn(100L);

        useCase.loadOne(1);

        verify(persistenceService).saveSyntheticSeasonAndEpisodes(100L, 12, 24, firstAirDate);
        verify(persistenceService).savePersons(personsSerial, 100L);
    }

    @Test
    void loadOnePhase1DoesNotCreateSyntheticSeasonForMovie() {
        Media movie = media(2L, null, "MOVIE", null, null, null);
        AnilistMappedContent mappedMovie = mappedContentWithDetails(
                ContentType.MOVIE, new SeriesDetails(null, 12, null, null, null, 24, List.of()));
        AnilistMappedPersons personsMovie = mappedPersonsWithRole(2L);

        when(anilistClient.getAnimePage(1, 50)).thenReturn(response(pageInfo(false, 1, 1), List.of(movie)));
        when(contentMapper.map(movie)).thenReturn(mappedMovie);
        when(personMapper.map(movie)).thenReturn(personsMovie);
        when(persistenceService.saveContent(mappedMovie)).thenReturn(200L);

        useCase.loadOne(1);

        verify(persistenceService, never()).saveSyntheticSeasonAndEpisodes(any(), any(), any(), any());
        verify(persistenceService).savePersons(personsMovie, 200L);
    }

    @Test
    void loadOnePhase1CallsSyntheticSeasonWithNullEpisodesForSeries() {
        Media serial = media(1L, null, "TV", null, null, null);
        LocalDate firstAirDate = LocalDate.of(2024, 2, 3);
        AnilistMappedContent mappedSerial = mappedContentWithDetails(
                ContentType.SERIES, new SeriesDetails(null, null, firstAirDate, null, null, 24, List.of()));
        AnilistMappedPersons personsSerial = mappedPersonsWithRole(1L);

        when(anilistClient.getAnimePage(1, 50)).thenReturn(response(pageInfo(false, 1, 1), List.of(serial)));
        when(contentMapper.map(serial)).thenReturn(mappedSerial);
        when(personMapper.map(serial)).thenReturn(personsSerial);
        when(persistenceService.saveContent(mappedSerial)).thenReturn(100L);

        useCase.loadOne(1);

        verify(persistenceService).saveSyntheticSeasonAndEpisodes(100L, null, 24, firstAirDate);
    }

    private static AnilistMappedContent mappedContentWithTag(short tagId) {
        return new AnilistMappedContent(
                null,
                null,
                List.of(new ContentTag(tagId, null, false)));
    }

    private static AnilistMappedContent mappedContentWithDetails(ContentType contentType, SeriesDetails details) {
        return new AnilistMappedContent(
                Content.builder()
                        .contentType(contentType)
                        .details(details)
                        .build(),
                null,
                List.of());
    }

    private static AnilistMappedPersons mappedPersonsWithRole(long personExternalId) {
        return new AnilistMappedPersons(
                List.of(),
                List.of(new AnilistPersonRole(
                        personExternalId,
                        (short) 1,
                        "character-" + personExternalId,
                        null,
                        ContentRoleType.CAST,
                        (short) 1)));
    }

    private static Media media(long id,
                               Integer episodes,
                               String format,
                               Characters characters,
                               Staff staff,
                               Relations relations) {
        return new Media(
                id,
                null,
                null,
                null,
                format,
                null,
                episodes,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                false,
                List.of(),
                List.of(),
                null,
                List.of(),
                characters,
                staff,
                relations);
    }

    private static Characters characters(PageInfo pageInfo) {
        return new Characters(pageInfo, List.of());
    }

    private static Staff staff(PageInfo pageInfo) {
        return new Staff(pageInfo, List.of());
    }

    private static Relations relations(RelationEdge... edges) {
        return new Relations(List.of(edges));
    }

    private static RelationEdge edge(String relationType, long targetMediaId) {
        return new RelationEdge(
                relationType,
                new RelatedMedia(targetMediaId, "ANIME", "TV", null));
    }

    private static PageInfo pageInfo(boolean hasNextPage, Integer currentPage, Integer lastPage) {
        return new PageInfo(hasNextPage, currentPage, lastPage, null, null);
    }

    private static AniListResponse response(PageInfo pageInfo, List<Media> media) {
        return new AniListResponse(
                new Data(new Page(pageInfo, media)),
                List.of());
    }
}
