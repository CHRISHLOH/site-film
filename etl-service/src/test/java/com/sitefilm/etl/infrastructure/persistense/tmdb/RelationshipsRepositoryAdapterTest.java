package com.sitefilm.etl.infrastructure.persistense.tmdb;

import com.sitefilm.etl.domain.model.ref.ContentPerson;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ParameterizedPreparedStatementSetter;
import org.springframework.jdbc.core.PreparedStatementSetter;

import java.sql.PreparedStatement;
import java.sql.Types;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class RelationshipsRepositoryAdapterTest {

    private final JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
    private final RelationshipsRepositoryAdapter adapter = new RelationshipsRepositoryAdapter(jdbcTemplate);

    @Test
    @SuppressWarnings("unchecked")
    void saveContentPersonPersistsLanguageAndUsesExpressionIndexConflictTarget() throws Exception {
        ContentPerson contentPerson = new ContentPerson(1L, 2L, (short) 3, "Hero", (short) 4, (short) 5);
        List<ContentPerson> contentPersons = List.of(contentPerson);

        adapter.saveContentPerson(contentPersons);

        ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<ParameterizedPreparedStatementSetter<ContentPerson>> setterCaptor =
                ArgumentCaptor.forClass(ParameterizedPreparedStatementSetter.class);
        verify(jdbcTemplate).batchUpdate(sqlCaptor.capture(), eq(contentPersons), eq(1), setterCaptor.capture());
        assertContentPersonSql(sqlCaptor.getValue());

        PreparedStatement ps = mock(PreparedStatement.class);
        setterCaptor.getValue().setValues(ps, contentPerson);
        verify(ps).setLong(1, 1L);
        verify(ps).setLong(2, 2L);
        verify(ps).setShort(3, (short) 3);
        verify(ps).setString(4, "Hero");
        verify(ps).setObject(5, (short) 4, Types.SMALLINT);
        verify(ps).setObject(6, (short) 5, Types.SMALLINT);
    }

    @Test
    void saveOneContentPersonPersistsNullLanguageAndUsesExpressionIndexConflictTarget() throws Exception {
        ContentPerson contentPerson = new ContentPerson(1L, 2L, (short) 3, "Hero", (short) 4, null);

        adapter.saveOneContentPerson(contentPerson);

        ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<PreparedStatementSetter> setterCaptor =
                ArgumentCaptor.forClass(PreparedStatementSetter.class);
        verify(jdbcTemplate).update(sqlCaptor.capture(), setterCaptor.capture());
        assertContentPersonSql(sqlCaptor.getValue());

        PreparedStatement ps = mock(PreparedStatement.class);
        setterCaptor.getValue().setValues(ps);
        verify(ps).setLong(1, 1L);
        verify(ps).setLong(2, 2L);
        verify(ps).setShort(3, (short) 3);
        verify(ps).setString(4, "Hero");
        verify(ps).setObject(5, (short) 4, Types.SMALLINT);
        verify(ps).setObject(6, null, Types.SMALLINT);
    }

    private static void assertContentPersonSql(String sql) {
        assertThat(sql)
                .contains("content_id, person_id, career_id, character_name, display_order_in_content, language_id")
                .contains("VALUES (?, ?, ?, ?, ?, ?)")
                .contains("ON CONFLICT (content_id, person_id, career_id, COALESCE(character_name, ''), COALESCE(language_id, 0)) DO NOTHING");
    }
}
