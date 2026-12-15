package com.sitefilm.etl.infrastructure.persistense.anilist;

import com.sitefilm.etl.application.mapper.anilist.AnilistMappedPersons;
import com.sitefilm.etl.application.mapper.anilist.AnilistMappedContent;
import com.sitefilm.etl.application.mapper.anilist.AnilistPersonRole;
import com.sitefilm.etl.domain.model.content.AnimeDetails;
import com.sitefilm.etl.domain.model.content.Content;
import com.sitefilm.etl.domain.model.content.Season;
import com.sitefilm.etl.domain.model.enums.ContentRoleType;
import com.sitefilm.etl.domain.model.person.Person;
import com.sitefilm.etl.domain.model.ref.ContentGenre;
import com.sitefilm.etl.domain.model.ref.ContentPerson;
import com.sitefilm.etl.domain.model.ref.ContentRelation;
import com.sitefilm.etl.domain.model.ref.ContentTag;
import com.sitefilm.etl.domain.model.ref.EpisodeInsertRow;
import com.sitefilm.etl.domain.port.repository.AnimeDetailsRepositoryPort;
import com.sitefilm.etl.domain.port.repository.ContentRelationsRepositoryPort;
import com.sitefilm.etl.domain.port.repository.ContentTagRepositoryPort;
import com.sitefilm.etl.domain.port.repository.RelationshipsRepositoryPort;
import com.sitefilm.etl.domain.port.repository.SeriesDetailsRepositoryPort;
import com.sitefilm.etl.infrastructure.persistense.tmdb.service.ContentPersistenceService;
import com.sitefilm.etl.infrastructure.persistense.tmdb.service.PersonPersistenceService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class AniListPersistenceServiceTest {

    private final ContentPersistenceService contentPersistenceService = mock(ContentPersistenceService.class);
    private final AnimeDetailsRepositoryPort animeDetailsRepository = mock(AnimeDetailsRepositoryPort.class);
    private final ContentTagRepositoryPort contentTagRepository = mock(ContentTagRepositoryPort.class);
    private final RelationshipsRepositoryPort relationshipsRepository = mock(RelationshipsRepositoryPort.class);
    private final PersonPersistenceService personPersistenceService = mock(PersonPersistenceService.class);
    private final ContentRelationsRepositoryPort contentRelationsRepository = mock(ContentRelationsRepositoryPort.class);
    private final SeriesDetailsRepositoryPort seriesDetailsRepository = mock(SeriesDetailsRepositoryPort.class);

    private final AniListPersistenceService service = new AniListPersistenceService(
            contentPersistenceService,
            animeDetailsRepository,
            contentTagRepository,
            relationshipsRepository,
            personPersistenceService,
            contentRelationsRepository,
            seriesDetailsRepository
    );

    @Test
    void saveContentPersistsContentDetailsTagsAndGenresWithContentId() {
        Content content = Content.builder()
                .externalId(100L)
                .genres(Set.of(
                        new ContentGenre(null, (short) 1, (short) 1),
                        new ContentGenre(null, (short) 16, (short) 2)))
                .build();
        AnimeDetails animeDetails = new AnimeDetails((short) 1, (short) 2024);
        List<ContentTag> tags = List.of(new ContentTag((short) 5, (short) 80, Boolean.FALSE));
        AnilistMappedContent mapped = new AnilistMappedContent(content, animeDetails, tags);
        when(contentPersistenceService.save(content)).thenReturn(42L);

        Long contentId = service.saveContent(mapped);

        assertThat(contentId).isEqualTo(42L);
        verify(contentPersistenceService).save(content);
        verify(animeDetailsRepository).saveAnimeDetails(animeDetails, 42L);
        verify(contentTagRepository).saveTags(tags, 42L);

        ArgumentCaptor<List<ContentGenre>> genresCaptor = ArgumentCaptor.forClass(List.class);
        verify(relationshipsRepository).saveGenres(genresCaptor.capture());
        assertThat(genresCaptor.getValue()).containsExactlyInAnyOrder(
                new ContentGenre(42L, (short) 1, (short) 1),
                new ContentGenre(42L, (short) 16, (short) 2));
    }

    @Test
    void savePersonsMapsRolesWithSavedPersonIdsAndSkipsUnknownPersons() {
        Person known = Person.builder().id(10L).externalId(100L).build();
        Person unknown = Person.builder().id(11L).externalId(200L).build();
        AnilistMappedPersons mapped = new AnilistMappedPersons(
                List.of(known, unknown),
                List.of(
                        new AnilistPersonRole(100L, (short) 3, "Hero", (short) 7, ContentRoleType.CAST, (short) 1),
                        new AnilistPersonRole(999L, (short) 4, "Missing", (short) 7, ContentRoleType.CAST, (short) 2)
                ));
        when(personPersistenceService.save(mapped.persons())).thenReturn(Set.of(known, unknown));

        service.savePersons(mapped, 42L);

        verify(personPersistenceService).save(mapped.persons());
        ArgumentCaptor<List<ContentPerson>> personsCaptor = ArgumentCaptor.forClass(List.class);
        verify(relationshipsRepository).saveContentPerson(personsCaptor.capture());
        assertThat(personsCaptor.getValue()).containsExactly(
                new ContentPerson(42L, 10L, (short) 3, "Hero", (short) 1, (short) 7));
    }

    @Test
    void saveRelationsDelegatesToRepository() {
        List<ContentRelation> relations = List.of(new ContentRelation(1L, 2L, (short) 2, (short) 2));

        service.saveRelations(relations);

        verify(contentRelationsRepository).saveRelations(relations);
    }

    @Test
    void saveSyntheticSeasonAndEpisodesInsertsSeasonAndEpisodes() {
        LocalDate firstAirDate = LocalDate.of(2024, 1, 5);
        when(seriesDetailsRepository.findSeasonIds(42L)).thenReturn(Map.of((short) 1, 7L));

        service.saveSyntheticSeasonAndEpisodes(42L, 12, 24, firstAirDate);

        ArgumentCaptor<List<Season>> seasonsCaptor = ArgumentCaptor.forClass(List.class);
        verify(seriesDetailsRepository).insertSeasons(seasonsCaptor.capture(), eq(42L));
        assertThat(seasonsCaptor.getValue()).containsExactly(
                new Season(1, 12, firstAirDate, null, null, null, List.of(), List.of()));

        ArgumentCaptor<List<EpisodeInsertRow>> episodesCaptor = ArgumentCaptor.forClass(List.class);
        verify(seriesDetailsRepository).insertEpisodes(episodesCaptor.capture());
        assertThat(episodesCaptor.getValue())
                .hasSize(12)
                .allSatisfy(row -> {
                    assertThat(row.seasonId()).isEqualTo(7L);
                    assertThat(row.runtime()).isEqualTo(24);
                    assertThat(row.airDate()).isNull();
                    assertThat(row.episodeType()).isNull();
                    assertThat(row.externalId()).isNull();
                })
                .extracting(EpisodeInsertRow::episodeNumber)
                .containsExactly(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12);
    }

    @Test
    void saveSyntheticSeasonAndEpisodesIsNoOpForNullOrNonPositiveEpisodeCount() {
        service.saveSyntheticSeasonAndEpisodes(42L, null, 24, LocalDate.of(2024, 1, 5));
        service.saveSyntheticSeasonAndEpisodes(42L, 0, 24, LocalDate.of(2024, 1, 5));

        verifyNoInteractions(seriesDetailsRepository);
    }

    @Test
    void saveSyntheticSeasonAndEpisodesDoesNotInsertEpisodesWhenSeasonIdMissing() {
        when(seriesDetailsRepository.findSeasonIds(42L)).thenReturn(Map.of());

        service.saveSyntheticSeasonAndEpisodes(42L, 12, 24, LocalDate.of(2024, 1, 5));

        verify(seriesDetailsRepository).insertSeasons(anyList(), eq(42L));
        verify(seriesDetailsRepository, never()).insertEpisodes(anyList());
    }
}
