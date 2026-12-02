package com.sitefilm.etl.application.aggregator;

import com.sitefilm.etl.application.cache.DictionaryRegistry;
import com.sitefilm.etl.domain.model.content.*;
import com.sitefilm.etl.domain.model.dictionaries.Career;
import com.sitefilm.etl.domain.model.person.CareerType;
import com.sitefilm.etl.domain.model.enums.DictionaryType;
import com.sitefilm.etl.domain.model.failed.EntityType;
import com.sitefilm.etl.domain.model.failed.FailedRecord;
import com.sitefilm.etl.domain.model.failed.Stage;
import com.sitefilm.etl.domain.model.provider.*;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoleCollectorTest {

    private static final long EPISODE_ID = 10L;
    private static final Career ACTORS_CAREER = new Career((short) 4, CareerType.ACTORS, Map.of("en-US", "Test"));
    private static final Career DIRECTING_CAREER = new Career((short) 6, CareerType.DIRECTING, Map.of("en-US", "Test"));

    @Mock
    private DictionaryRegistry registry;

    @Mock
    private FailedRecordsRepository failedRecordsRepository;

    @Mock
    private FailedRecordFactory failedRecordFactory;

    private RoleCollector collector;

    @BeforeEach
    void setUp() {
        collector = new RoleCollector(registry, failedRecordsRepository, failedRecordFactory);
    }

    @Test
    void collectRoles_castOnly() {
        when(registry.getCareer(any())).thenReturn(ACTORS_CAREER);

        Map<Long, List<ProviderRole>> result = collector.collectRoles(credits(
                List.of(new ProviderCast(101L, "Hero", (short) 1)), List.of()));

        assertThat(result).hasSize(1);
        List<ProviderRole> roles = result.get(101L);
        assertThat(roles).hasSize(1);
        assertThat(roles.getFirst().character()).isEqualTo("Hero");
        assertThat(roles.getFirst().order()).isEqualTo((short) 1);
        assertThat(roles.getFirst().guest()).isFalse();
    }

    @Test
    void collectRoles_skipsNullCast() {
        when(registry.getCareer(any())).thenReturn(ACTORS_CAREER);
        List<ProviderCast> castList = new ArrayList<>();
        castList.add(new ProviderCast(101L, "Hero", (short) 1));
        castList.add(null);

        Map<Long, List<ProviderRole>> result = collector.collectRoles(credits(castList, List.of()));
        assertThat(result).hasSize(1);
    }

    @Test
    void collectRoles_skipsNullExternalId() {
        Map<Long, List<ProviderRole>> result = collector.collectRoles(credits(
                List.of(new ProviderCast(null, "Hero", (short) 1)), List.of()));
        assertThat(result).isEmpty();
    }

    @Test
    void collectRoles_crewOnly() {
        when(registry.getCareer(any())).thenReturn(DIRECTING_CAREER);

        Map<Long, List<ProviderRole>> result = collector.collectRoles(credits(
                List.of(), List.of(new ProviderCrew(102L, "Directing", "Director"))));

        assertThat(result).hasSize(1);
        assertThat(result.get(102L)).hasSize(1);
    }

    @Test
    void collectRoles_skipsNullCrew() {
        when(registry.getCareer(any())).thenReturn(DIRECTING_CAREER);
        List<ProviderCrew> crewList = new ArrayList<>();
        crewList.add(new ProviderCrew(102L, "Directing", "Director"));
        crewList.add(null);

        Map<Long, List<ProviderRole>> result = collector.collectRoles(credits(List.of(), crewList));
        assertThat(result).hasSize(1);
    }

    @Test
    void collectRoles_skipsCrewWithNullDepartment() {
        Map<Long, List<ProviderRole>> result = collector.collectRoles(credits(
                List.of(), List.of(new ProviderCrew(102L, null, "Director"))));
        assertThat(result).isEmpty();
    }

    @Test
    void collectRoles_skipsCrewWithNullJob() {
        Map<Long, List<ProviderRole>> result = collector.collectRoles(credits(
                List.of(), List.of(new ProviderCrew(102L, "Directing", null))));
        assertThat(result).isEmpty();
    }

    @Test
    void collectRoles_unknownCareer_writesFailedRecordAndSkips() {
        when(registry.getCareer(any())).thenReturn(null);
        FailedRecord record = new FailedRecord(null, EntityType.RELATIONSHIP, 102L, Stage.DICTIONARY,
                "UnknownDictionaryKey", "нет маппинга", "{}", null);
        when(failedRecordFactory.getUnknownDictionaryKeyFailedRecord(
                EntityType.RELATIONSHIP, 102L, DictionaryType.CAREER, "Director")).thenReturn(record);

        Map<Long, List<ProviderRole>> result = collector.collectRoles(credits(
                List.of(), List.of(new ProviderCrew(102L, "Directing", "Director"))));

        assertThat(result).isEmpty();
        verify(failedRecordsRepository).saveFailedRecord(record);
    }

    @Test
    void collectRoles_dedupPersonWithMultipleRoles() {
        when(registry.getCareer(any())).thenReturn(ACTORS_CAREER);

        Map<Long, List<ProviderRole>> result = collector.collectRoles(credits(
                List.of(new ProviderCast(101L, "Hero", (short) 1),
                        new ProviderCast(101L, "Villain", (short) 2)),
                List.of()));

        assertThat(result).hasSize(1);
        assertThat(result.get(101L)).hasSize(1);
        assertThat(result.get(101L).getFirst().character()).isEqualTo("Hero");
    }

    @Test
    void collectEpisodeRoles_buildsFromSeriesDetails() {
        when(registry.getCareer(any())).thenReturn(ACTORS_CAREER);

        SeriesDetails details = seriesDetails(episode(List.of(
                new EpisodeCredit(201L, "Guest", (short) 1, null, null, true),
                new EpisodeCredit(202L, null, null, "Directing", "Director", false))));

        Map<Long, Map<Long, List<ProviderRole>>> result = collector.collectEpisodeRoles(details);

        assertThat(result).hasSize(1);
        Map<Long, List<ProviderRole>> personRoles = result.get(EPISODE_ID);
        assertThat(personRoles).hasSize(2);
        assertThat(personRoles.get(201L).getFirst().guest()).isTrue();
        assertThat(personRoles.get(202L).getFirst().guest()).isFalse();
    }

    @Test
    void collectEpisodeRoles_skipsNullExternalIdEpisode() {
        SeriesDetails details = seriesDetails(new Episode(null, 1, 1, "Ep", "Overview", null, 60, "standard", List.of(), List.of()));
        assertThat(collector.collectEpisodeRoles(details)).isEmpty();
    }

    @Test
    void collectEpisodeRoles_skipsNullCredits() {
        SeriesDetails details = seriesDetails(episode(null));
        Map<Long, Map<Long, List<ProviderRole>>> result = collector.collectEpisodeRoles(details);
        assertThat(result.get(EPISODE_ID)).isEmpty();
    }

    @Test
    void collectEpisodeRoles_skipsNullCreditExternalId() {
        SeriesDetails details = seriesDetails(episode(
                List.of(new EpisodeCredit(null, "Guest", (short) 1, null, null, true))));
        Map<Long, Map<Long, List<ProviderRole>>> result = collector.collectEpisodeRoles(details);
        assertThat(result.get(EPISODE_ID)).isEmpty();
    }

    @Test
    void collectEpisodeRoles_skipsCrewWithNullDepartment() {
        SeriesDetails details = seriesDetails(episode(
                List.of(new EpisodeCredit(202L, null, null, null, null, false))));
        Map<Long, Map<Long, List<ProviderRole>>> result = collector.collectEpisodeRoles(details);
        assertThat(result.get(EPISODE_ID)).isEmpty();
    }

    @Test
    void episodePersonExternalIds_extractsUnique() {
        List<Long> ids = collector.episodePersonExternalIds(Map.of(
                10L, Map.of(1L, List.of(), 2L, List.of()),
                11L, Map.of(2L, List.of(), 3L, List.of())));
        assertThat(ids).containsExactlyInAnyOrder(1L, 2L, 3L);
    }

    @Test
    void episodePersonExternalIds_nullInput() {
        assertThat(collector.episodePersonExternalIds(null)).isEmpty();
    }

    private static ProviderCredits credits(List<ProviderCast> cast, List<ProviderCrew> crew) {
        return new ProviderCredits(cast, crew);
    }

    private static Episode episode(List<EpisodeCredit> credits) {
        return new Episode(EPISODE_ID, 1, 1, "Ep", "Overview", null, 60, "standard", credits, List.of());
    }

    private static SeriesDetails seriesDetails(Episode episode) {
        Season season = new Season(1, 1, null, "S1", "Overview", null, List.of(), List.of(episode));
        return new SeriesDetails(1, 1, null, null, null, null, null, List.of(season));
    }
}
