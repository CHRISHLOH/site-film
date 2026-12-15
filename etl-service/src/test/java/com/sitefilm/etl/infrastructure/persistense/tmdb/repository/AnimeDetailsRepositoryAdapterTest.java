package com.sitefilm.etl.infrastructure.persistense.tmdb.repository;

import com.sitefilm.etl.domain.model.content.AnimeDetails;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class AnimeDetailsRepositoryAdapterTest {

    private final JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
    private final AnimeDetailsRepositoryAdapter adapter = new AnimeDetailsRepositoryAdapter(jdbcTemplate);

    @Test
    void saveAnimeDetailsUpsertsWithParameters() {
        ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);

        adapter.saveAnimeDetails(new AnimeDetails((short) 3, (short) 2024), 42L);

        verify(jdbcTemplate).update(
                sqlCaptor.capture(),
                eq(42L),
                eq((short) 3),
                eq((short) 2024)
        );
        assertThat(sqlCaptor.getValue())
                .contains("INSERT INTO content_service.anime_details(content_id, release_season, season_year)")
                .contains("ON CONFLICT (content_id) DO UPDATE")
                .contains("release_season = COALESCE(EXCLUDED.release_season, anime_details.release_season)")
                .contains("season_year = COALESCE(EXCLUDED.season_year, anime_details.season_year)");
    }

    @Test
    void saveAnimeDetailsPassesNulls() {
        adapter.saveAnimeDetails(new AnimeDetails(null, null), 7L);

        verify(jdbcTemplate).update(
                org.mockito.ArgumentMatchers.anyString(),
                eq(7L),
                eq(null),
                eq(null)
        );
    }
}
