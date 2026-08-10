package com.sitefilm.etl.application.strategies;

import com.sitefilm.etl.application.aggregator.RoleCollector;
import com.sitefilm.etl.application.mapper.tmdb.PersonMapper;
import com.sitefilm.etl.application.model.enums.LoadContentType;
import com.sitefilm.etl.application.strategies.context.ContentLoadContext;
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

    @Mock
    private PersonMapper personMapper;
    @Mock
    private PersonRepositoryPort personRepositoryPort;
    @Mock
    private PersonProviderPort personProviderPort;
    @Mock
    private RoleCollector roleCollector;

    @InjectMocks
    private FetchPersons fetchPersons;

    @Test
    void fetchesNewPersons_skipsExisting() {
        ProviderCredits credits = new ProviderCredits(
                List.of(new ProviderCast(1L, "Hero", (short) 1)),
                List.of(new ProviderCrew(2L, "Directing", "Director"))
        );
        when(personMapper.concatPersons(credits)).thenReturn(List.of(1L, 2L));
        when(roleCollector.episodePersonExternalIds(any())).thenReturn(List.of());
        when(personRepositoryPort.getPersonsWithId(any())).thenReturn(
                List.of(new PersonIds(10L, 1L)));
        when(personProviderPort.fetchPersons(any(), anySet()))
                .thenReturn(List.of(new ProviderPerson("New", null, null, null, null, null,
                        2L, Source.TMDB, List.of())));
        Person newPerson = Person.builder().name("New").externalId(2L)
                .source(Source.TMDB).build();
        when(personMapper.aggregateToDomain(any())).thenReturn(List.of(newPerson));
        when(roleCollector.collectRoles(credits)).thenReturn(Map.of(
                1L, List.of(new ProviderRole(1L, ContentRoleType.CAST, (short) 1, "Hero", (short) 4, false)),
                2L, List.of(new ProviderRole(2L, ContentRoleType.CREW, null, null, (short) 6, false))
        ));

        ContentLoadContext context = buildContext(credits, ContentType.SERIES);

        ContentLoadContext result = fetchPersons.execute(context);

        assertThat(result.newPersons()).hasSize(1);
        assertThat(result.newPersons().getFirst().getExternalId()).isEqualTo(2L);
        assertThat(result.existingPersonIds()).hasSize(1);
        assertThat(result.existingPersonIds().getFirst().external_id()).isEqualTo(1L);
        assertThat(result.personRoles()).hasSize(2);
    }

    @Test
    void fetchesEpisodeOnlyPersons_asAugmentedCredits() {
        ProviderCredits credits = new ProviderCredits(List.of(), List.of());
        when(personMapper.concatPersons(credits)).thenReturn(List.of());
        when(roleCollector.episodePersonExternalIds(any())).thenReturn(List.of(3L, 4L));
        when(personRepositoryPort.getPersonsWithId(any())).thenReturn(List.of());
        when(personProviderPort.fetchPersons(any(), anySet()))
                .thenReturn(List.of(new ProviderPerson("Ep", null, null, null, null, null,
                        3L, Source.TMDB, List.of())));
        when(personMapper.aggregateToDomain(any())).thenReturn(List.of(
                Person.builder().externalId(3L).source(Source.TMDB).build()));
        when(roleCollector.collectRoles(any())).thenReturn(Map.of());

        ContentLoadContext context = buildContext(credits, ContentType.SERIES);

        ContentLoadContext result = fetchPersons.execute(context);

        assertThat(result.newPersons()).hasSize(1);
    }

    @Test
    void allPersonsExist_noFetch() {
        ProviderCredits credits = new ProviderCredits(
                List.of(new ProviderCast(1L, "Hero", (short) 1)),
                List.of()
        );
        when(personMapper.concatPersons(credits)).thenReturn(List.of(1L));
        when(roleCollector.episodePersonExternalIds(any())).thenReturn(List.of());
        when(personRepositoryPort.getPersonsWithId(any())).thenReturn(
                List.of(new PersonIds(10L, 1L)));
        when(roleCollector.collectRoles(credits)).thenReturn(Map.of(
                1L, List.of(new ProviderRole(1L, ContentRoleType.CAST, (short) 1, "Hero", (short) 4, false))
        ));

        ContentLoadContext context = buildContext(credits, ContentType.MOVIE);

        ContentLoadContext result = fetchPersons.execute(context);

        assertThat(result.newPersons()).isEmpty();
        assertThat(result.existingPersonIds()).hasSize(1);
    }

    @Test
    void movieContent_noEpisodeRoles() {
        ProviderCredits credits = new ProviderCredits(
                List.of(new ProviderCast(1L, "Hero", (short) 1)),
                List.of()
        );
        when(personMapper.concatPersons(credits)).thenReturn(List.of(1L));
        when(roleCollector.episodePersonExternalIds(any())).thenReturn(List.of());
        when(personRepositoryPort.getPersonsWithId(any())).thenReturn(List.of());
        when(personProviderPort.fetchPersons(any(), anySet()))
                .thenReturn(List.of());
        when(personMapper.aggregateToDomain(any())).thenReturn(List.of());
        when(roleCollector.collectRoles(credits)).thenReturn(Map.of());

        ContentLoadContext context = buildContext(credits, ContentType.MOVIE);

        fetchPersons.execute(context);
    }

    private static ContentLoadContext buildContext(ProviderCredits credits, ContentType contentType) {
        Content content = Content.builder()
                .originalTitle("Test")
                .contentType(contentType)
                .externalId(1L)
                .source(Source.TMDB)
                .details(contentType == ContentType.SERIES
                        ? new SeriesDetails(1, 10, null, null, ContentStatus.RETURNING_SERIES,
                        SeriesType.SCRIPTED, null, List.of())
                        : new MovieDetails(null, null, null, null))
                .build();
        return ContentLoadContext.start(1L, LoadContentType.TMDB_SERIES)
                .withFetchedContent(credits, content);
    }
}
