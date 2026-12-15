package com.sitefilm.etl.infrastructure.persistense.anilist;

import com.sitefilm.etl.domain.model.dictionaries.Career;
import com.sitefilm.etl.domain.model.person.CareerType;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class AnilistDictionaryAdapterTest {

    private final JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
    private final AnilistDictionaryAdapter adapter = new AnilistDictionaryAdapter(jdbcTemplate);

    @Test
    void genreIdsByNameResolvesAllMappings() {
        mockMappings((short) 1, (short) 18);

        List<Short> ids = adapter.genreIdsByName("Action");

        assertThat(ids).containsExactly((short) 1, (short) 18);
        verify(jdbcTemplate).query(
                anyString(),
                any(RowMapper.class),
                eq((short) 1),
                eq((short) 2),
                eq("Action")
        );
    }

    @Test
    void genreIdsByNameIsCached() {
        mockMappings((short) 1);

        adapter.genreIdsByName("Action");
        adapter.genreIdsByName("Action");

        verify(jdbcTemplate, times(1))
                .query(anyString(), any(RowMapper.class), any(), any(), any());
    }

    @Test
    void unknownGenreNameResolvesToEmptyList() {
        mockMappings();

        assertThat(adapter.genreIdsByName("Unknown")).isEmpty();
    }

    @Test
    void blankGenreNameResolvesToEmptyListWithoutQuery() {
        assertThat(adapter.genreIdsByName("  ")).isEmpty();

        verifyNoInteractions(jdbcTemplate);
    }

    @Test
    void tagIdsByAnilistIdResolvesMappings() {
        mockMappings((short) 50);

        List<Short> ids = adapter.tagIdsByAnilistId(12345L);

        assertThat(ids).containsExactly((short) 50);
        verify(jdbcTemplate).query(
                anyString(),
                any(RowMapper.class),
                eq((short) 6),
                eq((short) 2),
                eq("12345")
        );
    }

    @Test
    void tagIdsByAnilistIdIsCached() {
        mockMappings((short) 50);

        adapter.tagIdsByAnilistId(12345L);
        adapter.tagIdsByAnilistId(12345L);

        verify(jdbcTemplate, times(1))
                .query(anyString(), any(RowMapper.class), any(), any(), any());
    }

    @Test
    void unknownTagIdResolvesToEmptyList() {
        mockMappings();

        assertThat(adapter.tagIdsByAnilistId(999L)).isEmpty();
    }

    @Test
    void nullTagIdResolvesToEmptyListWithoutQuery() {
        assertThat(adapter.tagIdsByAnilistId(null)).isEmpty();

        verifyNoInteractions(jdbcTemplate);
    }

    @Test
    void sourceTagIdResolvesWithSourcePrefix() {
        mockMappings((short) 70);

        Short tagId = adapter.sourceTagId("MANGA");

        assertThat(tagId).isEqualTo((short) 70);
        verify(jdbcTemplate).query(
                anyString(),
                any(RowMapper.class),
                eq((short) 6),
                eq((short) 2),
                eq("SOURCE:MANGA")
        );
    }

    @Test
    void unknownSourceTagResolvesToNull() {
        mockMappings();

        assertThat(adapter.sourceTagId("OTHER")).isNull();
    }

    @Test
    void sourceTagIdIsCached() {
        mockMappings((short) 70);

        adapter.sourceTagId("MANGA");
        adapter.sourceTagId("MANGA");

        verify(jdbcTemplate, times(1))
                .query(anyString(), any(RowMapper.class), any(), any(), any());
    }

    @Test
    void blankSourceTagResolvesToNullWithoutQuery() {
        assertThat(adapter.sourceTagId(null)).isNull();

        verifyNoInteractions(jdbcTemplate);
    }

    @Test
    void genreIdByCodeResolvesId() {
        mockByCode((short) 16);

        assertThat(adapter.genreIdByCode("animation")).isEqualTo((short) 16);
        verify(jdbcTemplate).query(
                anyString(),
                any(RowMapper.class),
                eq("animation")
        );
    }

    @Test
    void genreIdByCodeIsCached() {
        mockByCode((short) 16);

        adapter.genreIdByCode("animation");
        adapter.genreIdByCode("animation");

        verify(jdbcTemplate, times(1))
                .query(anyString(), any(RowMapper.class), any());
    }

    @Test
    void unknownGenreCodeResolvesToNull() {
        mockByCode();

        assertThat(adapter.genreIdByCode("unknown")).isNull();
    }

    @Test
    void careerByRoleResolvesWithAnilistPrefix() {
        mockCareers(new Career((short) 7, CareerType.DIRECTING, Map.of()));

        Career career = adapter.careerByRole("Director");

        assertThat(career).isNotNull();
        assertThat(career.getId()).isEqualTo((short) 7);
        assertThat(career.getType()).isEqualTo(CareerType.DIRECTING);
        assertThat(career.getTranslations()).isEmpty();
        verify(jdbcTemplate).query(
                anyString(),
                any(RowMapper.class),
                eq((short) 2),
                eq((short) 2),
                eq("ANILIST:Director")
        );
    }

    @Test
    void unknownCareerRoleResolvesToNull() {
        mockCareers();

        assertThat(adapter.careerByRole("Unknown Role")).isNull();
    }

    @Test
    void careerByRoleIsCached() {
        mockCareers(new Career((short) 7, CareerType.DIRECTING, Map.of()));

        adapter.careerByRole("Director");
        adapter.careerByRole("Director");

        verify(jdbcTemplate, times(1))
                .query(anyString(), any(RowMapper.class), any(), any(), any());
    }

    @Test
    void blankCareerRoleResolvesToNullWithoutQuery() {
        assertThat(adapter.careerByRole("  ")).isNull();

        verifyNoInteractions(jdbcTemplate);
    }

    @Test
    void relationTypeIdResolvesWithRelationTypeEntityType() {
        mockMappings((short) 2);

        Short relationTypeId = adapter.relationTypeId("SEQUEL");

        assertThat(relationTypeId).isEqualTo((short) 2);
        verify(jdbcTemplate).query(
                anyString(),
                any(RowMapper.class),
                eq((short) 9),
                eq((short) 2),
                eq("SEQUEL")
        );
    }

    @Test
    void relationTypeIdIsCached() {
        mockMappings((short) 2);

        adapter.relationTypeId("SEQUEL");
        adapter.relationTypeId("SEQUEL");

        verify(jdbcTemplate, times(1))
                .query(anyString(), any(RowMapper.class), any(), any(), any());
    }

    @Test
    void unknownRelationTypeResolvesToNull() {
        mockMappings();

        assertThat(adapter.relationTypeId("UNKNOWN")).isNull();
    }

    @Test
    void blankRelationTypeResolvesToNullWithoutQuery() {
        assertThat(adapter.relationTypeId("  ")).isNull();

        verifyNoInteractions(jdbcTemplate);
    }

    @SuppressWarnings("unchecked")
    private void mockCareers(Career... careers) {
        when(jdbcTemplate.query(anyString(), any(RowMapper.class), any(), any(), any()))
                .thenReturn(List.of(careers));
    }

    @SuppressWarnings("unchecked")
    private void mockMappings(Short... ids) {
        when(jdbcTemplate.query(anyString(), any(RowMapper.class), any(), any(), any()))
                .thenReturn(List.of(ids));
    }

    @SuppressWarnings("unchecked")
    private void mockByCode(Short... ids) {
        when(jdbcTemplate.query(anyString(), any(RowMapper.class), any()))
                .thenReturn(List.of(ids));
    }
}
