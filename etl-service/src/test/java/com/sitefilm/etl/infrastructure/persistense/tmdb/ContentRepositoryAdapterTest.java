package com.sitefilm.etl.infrastructure.persistense.tmdb;

import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.content.Content;
import com.sitefilm.etl.domain.model.content.enums.AgeRating;
import com.sitefilm.etl.domain.model.content.enums.ContentType;
import com.sitefilm.etl.domain.model.enums.ExternalRefEntityType;
import com.sitefilm.etl.domain.model.enums.ExternalRefKind;
import com.sitefilm.etl.domain.port.repository.ExternalRefRepositoryPort;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ContentRepositoryAdapterTest {

    private final JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
    private final ExternalRefRepositoryPort externalRefRepository = mock(ExternalRefRepositoryPort.class);
    private final ContentRepositoryAdapter adapter = new ContentRepositoryAdapter(jdbcTemplate, externalRefRepository);

    @Test
    void contentBuilderExposesAnimeFields() {
        Content content = Content.builder()
                .originalTitle("Anime")
                .contentType(ContentType.SERIES)
                .mediaFormatId((short) 3)
                .isAdult(true)
                .originCountryId((short) 4)
                .build();

        assertThat(content.getMediaFormatId()).isEqualTo((short) 3);
        assertThat(content.getIsAdult()).isTrue();
        assertThat(content.getOriginCountryId()).isEqualTo((short) 4);
    }

    @Test
    @SuppressWarnings("unchecked")
    void insertDefaultsIsAdultToFalseAndPersistsAnimeFields() {
        Content content = Content.builder()
                .originalTitle("Anime")
                .contentType(ContentType.SERIES)
                .statusId((short) 2)
                .ageRating(AgeRating.TWELVE_PLUS)
                .posterUrl("poster")
                .originalLanguageId((short) 1)
                .mediaFormatId((short) 3)
                .isAdult(null)
                .originCountryId((short) 4)
                .externalId(100L)
                .source(Source.ANILIST)
                .build();
        when(externalRefRepository.findEntityId(Source.ANILIST, ExternalRefKind.ANILIST_MEDIA, 100L))
                .thenReturn(null);
        when(jdbcTemplate.queryForObject(any(String.class), any(RowMapper.class), any(), any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(77L);
        ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);

        Long id = adapter.saveContent(content);

        assertThat(id).isEqualTo(77L);
        verify(jdbcTemplate).queryForObject(
                sqlCaptor.capture(),
                any(RowMapper.class),
                eq("Anime"),
                eq((short) 2),
                eq((short) 2),
                eq(AgeRating.TWELVE_PLUS.getId()),
                eq("poster"),
                eq((short) 1),
                eq((short) 3),
                eq(false),
                eq((short) 4)
        );
        assertThat(sqlCaptor.getValue())
                .contains("media_format_id, is_adult, origin_country_id")
                .contains("VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)");
        verify(externalRefRepository).saveRef(
                Source.ANILIST, ExternalRefKind.ANILIST_MEDIA, 100L, ExternalRefEntityType.CONTENT, 77L);
    }

    @Test
    void updatePreservesExistingValuesWhenAnimeFieldsAreNull() {
        Content content = Content.builder()
                .originalTitle("Movie")
                .contentType(ContentType.MOVIE)
                .statusId((short) 1)
                .ageRating(AgeRating.TWELVE_PLUS)
                .posterUrl("poster")
                .originalLanguageId((short) 2)
                .externalId(200L)
                .source(Source.TMDB)
                .build();
        when(externalRefRepository.findEntityId(Source.TMDB, ExternalRefKind.TMDB_MOVIE, 200L))
                .thenReturn(55L);
        ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);

        Long id = adapter.saveContent(content);

        assertThat(id).isEqualTo(55L);
        verify(jdbcTemplate).update(
                sqlCaptor.capture(),
                eq("Movie"),
                eq((short) 1),
                eq(AgeRating.TWELVE_PLUS.getId()),
                eq("poster"),
                eq((short) 2),
                isNull(),
                isNull(),
                isNull(),
                eq(55L)
        );
        assertThat(sqlCaptor.getValue())
                .contains("media_format_id = COALESCE(?, media_format_id)")
                .contains("is_adult = COALESCE(?, is_adult)")
                .contains("origin_country_id = COALESCE(?, origin_country_id)");
    }

    @Test
    void updatePassesProvidedAnimeFields() {
        Content content = Content.builder()
                .originalTitle("Anime")
                .contentType(ContentType.SERIES)
                .statusId((short) 2)
                .posterUrl("poster")
                .originalLanguageId((short) 1)
                .mediaFormatId((short) 3)
                .isAdult(true)
                .originCountryId((short) 4)
                .externalId(300L)
                .source(Source.ANILIST)
                .build();
        when(externalRefRepository.findEntityId(Source.ANILIST, ExternalRefKind.ANILIST_MEDIA, 300L))
                .thenReturn(66L);

        adapter.saveContent(content);

        verify(jdbcTemplate).update(
                any(String.class),
                eq("Anime"),
                eq((short) 2),
                isNull(),
                eq("poster"),
                eq((short) 1),
                eq((short) 3),
                eq(true),
                eq((short) 4),
                eq(66L)
        );
        verify(externalRefRepository, org.mockito.Mockito.never()).saveRef(any(), any(), anyLong(), any(), anyLong());
    }

    @Test
    void kindForAnilistUsesAnilistMediaForLookup() {
        Content content = Content.builder()
                .originalTitle("Anime")
                .contentType(ContentType.MOVIE)
                .statusId((short) 1)
                .externalId(400L)
                .source(Source.ANILIST)
                .build();
        when(externalRefRepository.findEntityId(Source.ANILIST, ExternalRefKind.ANILIST_MEDIA, 400L))
                .thenReturn(88L);

        adapter.saveContent(content);

        verify(externalRefRepository).findEntityId(Source.ANILIST, ExternalRefKind.ANILIST_MEDIA, 400L);
    }
}
