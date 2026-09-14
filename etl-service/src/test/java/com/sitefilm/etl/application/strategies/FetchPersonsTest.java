package com.sitefilm.etl.application.strategies;

import com.sitefilm.etl.application.aggregator.RoleCollector;
import com.sitefilm.etl.application.mapper.tmdb.PersonMapper;
import com.sitefilm.etl.application.model.enums.LoadContentType;
import com.sitefilm.etl.application.strategies.context.ContentLoadContext;
import com.sitefilm.etl.application.strategies.tmdb.FetchPersons;
import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.content.*;
import com.sitefilm.etl.domain.model.content.enums.ContentStatus;
import com.sitefilm.etl.domain.model.content.enums.ContentType;
import com.sitefilm.etl.domain.model.enums.ContentRoleType;
import com.sitefilm.etl.domain.model.enums.SeriesType;
import com.sitefilm.etl.domain.model.person.*;
import com.sitefilm.etl.domain.model.provider.*;
import com.sitefilm.etl.domain.port.api.PersonProviderPort;
import com.sitefilm.etl.domain.port.repository.PersonRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FetchPersonsTest {

    private static final long CAST_ID = 1L;
    private static final long CREW_ID = 2L;
    private static final long EP_PERSON_ID = 3L;
    private static final ProviderCast HERO = new ProviderCast(CAST_ID, "Hero", (short) 1);
    private static final ProviderCrew DIRECTOR = new ProviderCrew(CREW_ID, "Directing", "Director");

    @Mock
    private PersonMapper personMapper;
    @Mock
    private PersonRepositoryPort personRepo;
    @Mock
    private PersonProviderPort personProvider;
    @Mock
    private RoleCollector roleCollector;

    @InjectMocks
    private FetchPersons fetchPersons;

    @Test
    void fetchesNewPersons_skipsExisting() {
        ProviderCredits credits = credits();
        when(personMapper.concatPersons(credits)).thenReturn(List.of(CAST_ID, CREW_ID));
        when(roleCollector.episodePersonExternalIds(any())).thenReturn(List.of());
        when(personRepo.getPersonsWithId(any())).thenReturn(List.of(new PersonIds(10L, CAST_ID)));
        when(personProvider.fetchPersons(any(), anySet()))
                .thenReturn(List.of(person(CREW_ID)));
        when(personMapper.aggregateToDomain(any())).thenReturn(List.of(
                Person.builder().name("New").externalId(CREW_ID).source(Source.TMDB).build()));
        when(roleCollector.collectRoles(credits)).thenReturn(Map.of(
                CAST_ID, List.of(role(CAST_ID, ContentRoleType.CAST, (short) 1, "Hero", (short) 4)),
                CREW_ID, List.of(role(CREW_ID, ContentRoleType.CREW, null, null, (short) 6))));

        ContentLoadContext result = fetchPersons.execute(seriesContext(credits));

        assertThat(result.newPersons()).hasSize(1);
        assertThat(result.newPersons().getFirst().getExternalId()).isEqualTo(CREW_ID);
        assertThat(result.existingPersonIds()).hasSize(1);
        assertThat(result.personRoles()).hasSize(2);
    }

    @Test
    void fetchesEpisodeOnlyPersons_asAugmentedCredits() {
        ProviderCredits credits = credits();
        when(personMapper.concatPersons(credits)).thenReturn(List.of());
        when(roleCollector.episodePersonExternalIds(any())).thenReturn(List.of(EP_PERSON_ID));
        when(personRepo.getPersonsWithId(any())).thenReturn(List.of());
        when(personProvider.fetchPersons(any(), anySet())).thenReturn(List.of(person(EP_PERSON_ID)));
        when(personMapper.aggregateToDomain(any())).thenReturn(List.of(
                Person.builder().externalId(EP_PERSON_ID).source(Source.TMDB).build()));
        when(roleCollector.collectRoles(any())).thenReturn(Map.of());

        ContentLoadContext result = fetchPersons.execute(seriesContext(credits));

        assertThat(result.newPersons()).hasSize(1);
    }

    @Test
    void allPersonsExist_noFetch() {
        ProviderCredits credits = credits(HERO);
        when(personMapper.concatPersons(credits)).thenReturn(List.of(CAST_ID));
        when(roleCollector.episodePersonExternalIds(any())).thenReturn(List.of());
        when(personRepo.getPersonsWithId(any())).thenReturn(List.of(new PersonIds(10L, CAST_ID)));
        when(roleCollector.collectRoles(credits)).thenReturn(Map.of(
                CAST_ID, List.of(role(CAST_ID, ContentRoleType.CAST, (short) 1, "Hero", (short) 4))));

        ContentLoadContext result = fetchPersons.execute(movieContext(credits));

        assertThat(result.newPersons()).isEmpty();
        assertThat(result.existingPersonIds()).hasSize(1);
    }

    @Test
    void movieContent_noEpisodeRoles() {
        ProviderCredits credits = credits(HERO);
        when(personMapper.concatPersons(credits)).thenReturn(List.of(CAST_ID));
        when(roleCollector.episodePersonExternalIds(any())).thenReturn(List.of());
        when(personRepo.getPersonsWithId(any())).thenReturn(List.of());
        when(personProvider.fetchPersons(any(), anySet())).thenReturn(List.of());
        when(personMapper.aggregateToDomain(any())).thenReturn(List.of());
        when(roleCollector.collectRoles(credits)).thenReturn(Map.of());

        fetchPersons.execute(movieContext(credits));
    }

    private static ProviderCredits credits(ProviderCast... cast) {
        return credits(List.of(cast), List.of());
    }

    private static ProviderCredits credits() {
        return credits(List.of(HERO), List.of(DIRECTOR));
    }

    private static ProviderCredits credits(List<ProviderCast> cast, List<ProviderCrew> crew) {
        return new ProviderCredits(cast, crew);
    }

    private static ProviderRole role(Long externalId, ContentRoleType type, Short order,
                                     String character, Short careerId) {
        return new ProviderRole(externalId, type, order, character, careerId, false);
    }

    private static ProviderPerson person(Long externalId) {
        return new ProviderPerson("New", null, null, null, null, null, externalId, Source.TMDB, List.of());
    }

    private static ContentLoadContext seriesContext(ProviderCredits credits) {
        Content content = Content.builder().originalTitle("Test").contentType(ContentType.SERIES)
                .externalId(1L).source(Source.TMDB)
                .details(new SeriesDetails(1, 10, null, null, ContentStatus.RETURNING_SERIES,
                        SeriesType.SCRIPTED, null, List.of()))
                .build();
        return ContentLoadContext.start(1L, LoadContentType.TMDB_SERIES).withFetchedContent(credits, content);
    }

    private static ContentLoadContext movieContext(ProviderCredits credits) {
        Content content = Content.builder().originalTitle("Test").contentType(ContentType.MOVIE)
                .externalId(1L).source(Source.TMDB)
                .details(new MovieDetails(null, null, null, null))
                .build();
        return ContentLoadContext.start(1L, LoadContentType.TMDB_MOVIE).withFetchedContent(credits, content);
    }
}
