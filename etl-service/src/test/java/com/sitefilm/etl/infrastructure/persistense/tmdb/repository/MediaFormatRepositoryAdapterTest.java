package com.sitefilm.etl.infrastructure.persistense.tmdb.repository;

import com.sitefilm.etl.domain.model.Source;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MediaFormatRepositoryAdapterTest {

    private final JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
    private final MediaFormatRepositoryAdapter adapter = new MediaFormatRepositoryAdapter(jdbcTemplate);

    @Test
    void knownFormatResolvesCanonicalId() {
        mockQueryResult((short) 3);

        Short resolved = adapter.resolveId(Source.ANILIST, "TV");

        assertThat(resolved).isEqualTo((short) 3);
        verify(jdbcTemplate).query(
                anyString(),
                any(RowMapper.class),
                eq((short) 8),
                eq((short) 2),
                eq("TV")
        );
    }

    @Test
    void resolvedFormatIsCached() {
        mockQueryResult((short) 3);

        adapter.resolveId(Source.ANILIST, "TV");
        adapter.resolveId(Source.ANILIST, "TV");

        verify(jdbcTemplate, times(1))
                .query(anyString(), any(RowMapper.class), any(), any(), any());
    }

    @Test
    void unknownFormatResolvesToNull() {
        mockQueryResult();

        assertThat(adapter.resolveId(Source.ANILIST, "UNKNOWN")).isNull();
    }

    @Test
    void unknownFormatIsNotCached() {
        mockQueryResult();

        assertThat(adapter.resolveId(Source.ANILIST, "UNKNOWN")).isNull();
        assertThat(adapter.resolveId(Source.ANILIST, "UNKNOWN")).isNull();

        verify(jdbcTemplate, times(2))
                .query(anyString(), any(RowMapper.class), any(), any(), any());
    }

    @Test
    void nullSourceResolvesToNullWithoutQuery() {
        assertThat(adapter.resolveId(null, "TV")).isNull();

        verify(jdbcTemplate, times(0))
                .query(anyString(), any(RowMapper.class), any(), any(), any());
    }

    @Test
    void blankExternalKeyResolvesToNullWithoutQuery() {
        assertThat(adapter.resolveId(Source.ANILIST, "  ")).isNull();

        verify(jdbcTemplate, times(0))
                .query(anyString(), any(RowMapper.class), any(), any(), any());
    }

    @SuppressWarnings("unchecked")
    private void mockQueryResult(Short... ids) {
        when(jdbcTemplate.query(anyString(), any(RowMapper.class), any(), any(), any()))
                .thenReturn(List.of(ids));
    }
}
