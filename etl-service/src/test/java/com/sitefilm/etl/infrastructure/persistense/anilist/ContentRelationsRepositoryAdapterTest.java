package com.sitefilm.etl.infrastructure.persistense.anilist;

import com.sitefilm.etl.domain.model.ref.ContentRelation;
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

class ContentRelationsRepositoryAdapterTest {

    private final JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
    private final ContentRelationsRepositoryAdapter adapter = new ContentRelationsRepositoryAdapter(jdbcTemplate);

    @Test
    void saveRelationsBatchInsertsWithOnConflictDoNothing() throws Exception {
        List<ContentRelation> relations = List.of(
                new ContentRelation(10L, 20L, (short) 2, (short) 2),
                new ContentRelation(10L, 30L, (short) 1, (short) 2)
        );
        ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<ParameterizedPreparedStatementSetter> setterCaptor = ArgumentCaptor.forClass(ParameterizedPreparedStatementSetter.class);

        adapter.saveRelations(relations);

        verify(jdbcTemplate).batchUpdate(
                sqlCaptor.capture(),
                eq(relations),
                eq(2),
                setterCaptor.capture()
        );
        assertThat(sqlCaptor.getValue())
                .contains("INSERT INTO content_service.content_relations(from_content_id, to_content_id, relation_type_id, source)")
                .contains("VALUES (?, ?, ?, ?)")
                .contains("ON CONFLICT (from_content_id, to_content_id, relation_type_id) DO NOTHING");

        PreparedStatement firstPs = mock(PreparedStatement.class);
        setterCaptor.getValue().setValues(firstPs, relations.get(0));
        verify(firstPs).setLong(1, 10L);
        verify(firstPs).setLong(2, 20L);
        verify(firstPs).setShort(3, (short) 2);
        verify(firstPs).setShort(4, (short) 2);

        PreparedStatement secondPs = mock(PreparedStatement.class);
        setterCaptor.getValue().setValues(secondPs, relations.get(1));
        verify(secondPs).setLong(1, 10L);
        verify(secondPs).setLong(2, 30L);
        verify(secondPs).setShort(3, (short) 1);
        verify(secondPs).setShort(4, (short) 2);
    }

    @Test
    void emptyRelationsListIsNoOp() {
        adapter.saveRelations(List.of());

        verifyNoInteractions(jdbcTemplate);
    }

    @Test
    void nullRelationsListIsNoOp() {
        adapter.saveRelations(null);

        verifyNoInteractions(jdbcTemplate);
    }
}
