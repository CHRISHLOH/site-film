package com.sitefilm.etl.application.aggregator;

import com.sitefilm.etl.domain.model.enums.ContentRoleType;
import com.sitefilm.etl.domain.model.person.PersonRef;
import com.sitefilm.etl.domain.model.provider.ProviderRole;
import com.sitefilm.etl.domain.model.ref.ContentPerson;
import com.sitefilm.etl.domain.model.ref.RelationshipsAggregatedData;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class RelationshipsAggregatorTest {

    private final RelationshipsAggregator aggregator = new RelationshipsAggregator();

    @Test
    void tmdbContentPersonHasNullLanguageId() {
        PersonRef person = new PersonRef(10L, 500L);
        ProviderRole role = new ProviderRole(500L, ContentRoleType.CAST, (short) 1, "Hero", (short) 4, false);

        RelationshipsAggregatedData result = aggregator.aggregatedData(
                Set.of(),
                Set.of(),
                Set.of(),
                Set.of(person),
                7L,
                Map.of(500L, List.of(role))
        );

        assertThat(result.contentPerson()).containsExactly(
                new ContentPerson(7L, 10L, (short) 4, "Hero", (short) 1, null)
        );
        assertThat(result.contentPerson().getFirst().languageId()).isNull();
    }
}
