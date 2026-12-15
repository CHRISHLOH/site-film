package com.sitefilm.etl.infrastructure.persistense.tmdb.repository;

import com.sitefilm.etl.domain.model.ref.ContentTag;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ParameterizedPreparedStatementSetter;

import java.sql.PreparedStatement;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class ContentTagRepositoryAdapterTest {

    private final JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
    private final ContentTagRepositoryAdapter adapter = new ContentTagRepositoryAdapter(jdbcTemplate);

    @Test
    void saveTagsBatchInsertsWithMergeExpressions() throws Exception {
        List<ContentTag> tags = List.of(
                new ContentTag((short) 5, (short) 80, true),
                new ContentTag((short) 6, null, null)
        );
        ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<ParameterizedPreparedStatementSetter> setterCaptor = ArgumentCaptor.forClass(ParameterizedPreparedStatementSetter.class);

        adapter.saveTags(tags, 42L);

        verify(jdbcTemplate).batchUpdate(
                sqlCaptor.capture(),
                eq(tags),
                eq(2),
                setterCaptor.capture()
        );
        assertThat(sqlCaptor.getValue())
                .contains("INSERT INTO content_service.content_tags(content_id, tag_id, rank, is_spoiler)")
                .contains("ON CONFLICT (content_id, tag_id) DO UPDATE")
                .contains("GREATEST(content_tags.rank, EXCLUDED.rank)")
                .contains("(content_tags.is_spoiler OR EXCLUDED.is_spoiler)");

        PreparedStatement firstPs = mock(PreparedStatement.class);
        setterCaptor.getValue().setValues(firstPs, tags.get(0));
        verify(firstPs).setLong(1, 42L);
        verify(firstPs).setObject(2, (short) 5);
        verify(firstPs).setObject(3, (short) 80);
        verify(firstPs).setBoolean(4, true);

        PreparedStatement secondPs = mock(PreparedStatement.class);
        setterCaptor.getValue().setValues(secondPs, tags.get(1));
        verify(secondPs).setLong(1, 42L);
        verify(secondPs).setObject(2, (short) 6);
        verify(secondPs).setObject(3, null);
        verify(secondPs).setBoolean(4, false);
    }

    @Test
    void emptyTagsListIsNoOp() {
        adapter.saveTags(List.of(), 42L);

        verifyNoInteractions(jdbcTemplate);
    }

    @Test
    void nullTagsListIsNoOp() {
        adapter.saveTags(null, 42L);

        verifyNoInteractions(jdbcTemplate);
    }
}
