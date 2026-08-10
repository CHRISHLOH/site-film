package com.sitefilm.etl.application.aggregator;

import com.sitefilm.etl.application.cache.DictionaryRegistry;
import com.sitefilm.etl.domain.model.content.*;
import com.sitefilm.etl.domain.model.dictionaries.Career;
import com.sitefilm.etl.domain.model.person.CareerType;
import com.sitefilm.etl.domain.model.provider.*;
import org.jspecify.annotations.NonNull;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoleCollectorTest {

    @Mock
    private DictionaryRegistry registry;

    private RoleCollector collector;

    @BeforeEach
    void setUp() {
        collector = new RoleCollector(registry);
    }

    @Test
    void collectRoles_castOnly() {
        when(registry.getCareer(any())).thenReturn(career((short) 4, CareerType.ACTORS));

        ProviderCredits credits = new ProviderCredits(
                List.of(new ProviderCast(101L, "Hero", (short) 1)),
                List.of()
        );

        Map<Long, List<ProviderRole>> result = collector.collectRoles(credits);

        assertThat(result).hasSize(1);
        List<ProviderRole> roles = result.get(101L);
        assertThat(roles).hasSize(1);
        assertThat(roles.getFirst().character()).isEqualTo("Hero");
        assertThat(roles.getFirst().order()).isEqualTo((short) 1);
        assertThat(roles.getFirst().guest()).isFalse();
    }

    @Test
    void collectRoles_skipsNullCast() {
        when(registry.getCareer(any())).thenReturn(career((short) 4, CareerType.ACTORS));
        List<ProviderCast> castList = new ArrayList<>();
        castList.add(new ProviderCast(101L, "Hero", (short) 1));
        castList.add(null);

        ProviderCredits credits = new ProviderCredits(castList, List.of());

        Map<Long, List<ProviderRole>> result = collector.collectRoles(credits);

        assertThat(result).hasSize(1);
    }

    @Test
    void collectRoles_skipsNullExternalIdCast() {
        ProviderCredits credits = new ProviderCredits(
                List.of(new ProviderCast(null, "Hero", (short) 1)),
                List.of()
        );

        Map<Long, List<ProviderRole>> result = collector.collectRoles(credits);

        assertThat(result).isEmpty();
    }

    @Test
    void collectRoles_crewOnly() {
        when(registry.getCareer(any())).thenReturn(career((short) 6, CareerType.DIRECTING));

        ProviderCredits credits = new ProviderCredits(
                List.of(),
                List.of(new ProviderCrew(102L, "Directing", "Director"))
        );

        Map<Long, List<ProviderRole>> result = collector.collectRoles(credits);

        assertThat(result).hasSize(1);
        assertThat(result.get(102L)).hasSize(1);
    }

    @Test
    void collectRoles_skipsNullCrew() {
        when(registry.getCareer(any())).thenReturn(career((short) 6, CareerType.DIRECTING));

        List<ProviderCrew> crewList = new ArrayList<>();
        crewList.add(new ProviderCrew(102L, "Directing", "Director"));
        crewList.add(null);

        ProviderCredits credits = new ProviderCredits(List.of(), crewList);

        Map<Long, List<ProviderRole>> result = collector.collectRoles(credits);

        assertThat(result).hasSize(1);
    }

    @Test
    void collectRoles_skipsCrewWithNullDepartment() {
        ProviderCredits credits = new ProviderCredits(
                List.of(),
                List.of(new ProviderCrew(102L, null, "Director"))
        );

        Map<Long, List<ProviderRole>> result = collector.collectRoles(credits);

        assertThat(result).isEmpty();
    }

    @Test
    void collectRoles_skipsCrewWithNullJob() {
        ProviderCredits credits = new ProviderCredits(
                List.of(),
                List.of(new ProviderCrew(102L, "Directing", null))
        );

        Map<Long, List<ProviderRole>> result = collector.collectRoles(credits);

        assertThat(result).isEmpty();
    }

    @Test
    void collectRoles_dedupPersonWithMultipleRoles() {
        when(registry.getCareer(any())).thenReturn(career((short) 4, CareerType.ACTORS));

        ProviderCredits credits = new ProviderCredits(
                List.of(
                        new ProviderCast(101L, "Hero", (short) 1),
                        new ProviderCast(101L, "Villain", (short) 2)
                ),
                List.of()
        );

        Map<Long, List<ProviderRole>> result = collector.collectRoles(credits);

        assertThat(result).hasSize(1);
        assertThat(result.get(101L)).hasSize(1);
        assertThat(result.get(101L).getFirst().character()).isEqualTo("Hero");
    }

    @Test
    void collectEpisodeRoles_buildsFromSeriesDetails() {
        when(registry.getCareer(any())).thenReturn(career((short) 4, CareerType.ACTORS));

        SeriesDetails details = getSeriesDetails();

        Map<Long, Map<Long, List<ProviderRole>>> result = collector.collectEpisodeRoles(details);

        assertThat(result).hasSize(1);
        Map<Long, List<ProviderRole>> personRoles = result.get(10L);
        assertThat(personRoles).hasSize(2);
        assertThat(personRoles.get(201L).getFirst().guest()).isTrue();
        assertThat(personRoles.get(202L).getFirst().guest()).isFalse();
    }

    private static @NonNull SeriesDetails getSeriesDetails() {
        List<EpisodeCredit> credits = List.of(
                new EpisodeCredit(201L, "Guest", (short) 1, null, null, true),
                new EpisodeCredit(202L, null, null, "Directing", "Director", false)
        );
        Episode episode = new Episode(10L, 1, 1, "Ep", "Overview", null, 60, "standard", credits, List.of());
        Season season = new Season(1, 1, null, "S1", "Overview", null, List.of(), List.of(episode));
        return new SeriesDetails(1, 1, null, null, null, null, null, List.of(season));
    }

    @Test
    void collectEpisodeRoles_skipsNullExternalIdEpisode() {
        Episode episode = new Episode(null, 1, 1, "Ep", "Overview", null, 60, "standard", List.of(), List.of());
        Season season = new Season(1, 1, null, "S1", "Overview", null, List.of(), List.of(episode));
        SeriesDetails details = new SeriesDetails(1, 1, null, null, null, null, null, List.of(season));

        Map<Long, Map<Long, List<ProviderRole>>> result = collector.collectEpisodeRoles(details);

        assertThat(result).isEmpty();
    }

    @Test
    void collectEpisodeRoles_skipsNullCreditsEpisode() {
        Episode episode = new Episode(10L, 1, 1, "Ep", "Overview", null, 60, "standard", null, List.of());
        Season season = new Season(1, 1, null, "S1", "Overview", null, List.of(), List.of(episode));
        SeriesDetails details = new SeriesDetails(1, 1, null, null, null, null, null, List.of(season));

        Map<Long, Map<Long, List<ProviderRole>>> result = collector.collectEpisodeRoles(details);

        assertThat(result).isNotEmpty();
        assertThat(result.get(10L)).isEmpty();
    }

    @Test
    void collectEpisodeRoles_skipsNullCreditExternalId() {
        List<EpisodeCredit> credits = List.of(
                new EpisodeCredit(null, "Guest", (short) 1, null, null, true)
        );
        Episode episode = new Episode(10L, 1, 1, "Ep", "Overview", null, 60, "standard", credits, List.of());
        Season season = new Season(1, 1, null, "S1", "Overview", null, List.of(), List.of(episode));
        SeriesDetails details = new SeriesDetails(1, 1, null, null, null, null, null, List.of(season));

        Map<Long, Map<Long, List<ProviderRole>>> result = collector.collectEpisodeRoles(details);

        assertThat(result).isNotEmpty();
        assertThat(result.get(10L)).isEmpty();
    }

    @Test
    void collectEpisodeRoles_skipsCrewWithNullDepartment() {
        List<EpisodeCredit> credits = List.of(
                new EpisodeCredit(202L, null, null, null, null, false)
        );
        Episode episode = new Episode(10L, 1, 1, "Ep", "Overview", null, 60, "standard", credits, List.of());
        Season season = new Season(1, 1, null, "S1", "Overview", null, List.of(), List.of(episode));
        SeriesDetails details = new SeriesDetails(1, 1, null, null, null, null, null, List.of(season));

        Map<Long, Map<Long, List<ProviderRole>>> result = collector.collectEpisodeRoles(details);

        assertThat(result).isNotEmpty();
        assertThat(result.get(10L)).isEmpty();
    }

    @Test
    void episodePersonExternalIds_extractsUnique() {
        Map<Long, Map<Long, List<ProviderRole>>> episodeRoles = Map.of(
                10L, Map.of(1L, List.of(), 2L, List.of()),
                11L, Map.of(2L, List.of(), 3L, List.of())
        );

        List<Long> ids = collector.episodePersonExternalIds(episodeRoles);

        assertThat(ids).containsExactlyInAnyOrder(1L, 2L, 3L);
    }

    @Test
    void episodePersonExternalIds_nullInput() {
        assertThat(collector.episodePersonExternalIds(null)).isEmpty();
    }

    private static Career career(short id, CareerType type) {
        return new Career(id, type, Map.of("en-US", "Test"));
    }
}
