package com.sitefilm.etl.infrastructure.provider.anilist.client.request;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AnilistRequestTest {

    @Test
    void buildPhase1Query_containsRequiredFilterAndConnections() {
        String query = AnilistRequest.buildPhase1Query();

        assertThat(query).contains("query ($page: Int, $perPage: Int)");
        assertThat(query).contains("type: ANIME");
        assertThat(query).contains("sort: [ID_ASC]");
        assertThat(query).contains("isAdult: false");
        assertThat(query).contains("characters(");
        assertThat(query).contains("staff(");
        assertThat(query).contains("relations");
        assertThat(query).contains("tags");
        assertThat(query).contains("page: 1");
        assertThat(query).doesNotContain("$charsPage");
        assertThat(query).doesNotContain("$staffPage");
    }

    @Test
    void buildPhase1Query_doesNotContainDeferredFields() {
        String query = AnilistRequest.buildPhase1Query();

        assertThat(query).doesNotContain("studios");
        assertThat(query).doesNotContain("externalLinks");
        assertThat(query).doesNotContain("trailer");
        assertThat(query).doesNotContain("bannerImage");
        assertThat(query).doesNotContain("averageScore");
        assertThat(query).doesNotContain("popularity");
        assertThat(query).doesNotContain("siteUrl");
    }

    @Test
    void buildPhase1Query_matchesAnimeQuery() {
        assertThat(AnilistRequest.buildPhase1Query()).isEqualTo(AnilistRequest.ANIME_QUERY);
    }

    @Test
    void buildPhase2Query_bothConnections_includesBothAndAllVariables() {
        String query = AnilistRequest.buildPhase2Query(true, true);

        assertThat(query).contains("query ($page: Int, $perPage: Int, $charsPage: Int, $staffPage: Int)");
        assertThat(query).contains("characters(");
        assertThat(query).contains("staff(");
        assertThat(query).contains("$charsPage");
        assertThat(query).contains("$staffPage");
        assertThat(query).doesNotContain("relations");
        assertThat(query).doesNotContain("description");
        assertThat(query).doesNotContain("coverImage");
    }

    @Test
    void buildPhase2Query_onlyCharacters_includesCharsAndExcludesStaff() {
        String query = AnilistRequest.buildPhase2Query(true, false);

        assertThat(query).contains("query ($page: Int, $perPage: Int, $charsPage: Int)");
        assertThat(query).contains("characters(");
        assertThat(query).contains("$charsPage");
        assertThat(query).doesNotContain("$staffPage");
        assertThat(query).doesNotContain("staff");
    }

    @Test
    void buildPhase2Query_onlyStaff_includesStaffAndExcludesCharacters() {
        String query = AnilistRequest.buildPhase2Query(false, true);

        assertThat(query).contains("query ($page: Int, $perPage: Int, $staffPage: Int)");
        assertThat(query).contains("staff(");
        assertThat(query).contains("$staffPage");
        assertThat(query).doesNotContain("$charsPage");
        assertThat(query).doesNotContain("characters");
    }

    @Test
    void buildPhase2Query_neitherConnection_throws() {
        assertThatThrownBy(() -> AnilistRequest.buildPhase2Query(false, false))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void buildPhase2Variables_bothConnections_containsOnlyUsedKeys() {
        Map<String, Object> variables = AnilistRequest.buildPhase2Variables(2, 50, 3, 4, true, true);

        assertThat(variables)
                .containsOnlyKeys("page", "perPage", "charsPage", "staffPage")
                .containsEntry("page", 2)
                .containsEntry("perPage", 50)
                .containsEntry("charsPage", 3)
                .containsEntry("staffPage", 4);
    }

    @Test
    void buildPhase2Variables_onlyCharacters_excludesStaffPage() {
        Map<String, Object> variables = AnilistRequest.buildPhase2Variables(2, 50, 3, 4, true, false);

        assertThat(variables)
                .containsOnlyKeys("page", "perPage", "charsPage")
                .containsEntry("charsPage", 3);
    }

    @Test
    void buildPhase2Variables_onlyStaff_excludesCharsPage() {
        Map<String, Object> variables = AnilistRequest.buildPhase2Variables(2, 50, 3, 4, false, true);

        assertThat(variables)
                .containsOnlyKeys("page", "perPage", "staffPage")
                .containsEntry("staffPage", 4);
    }

    @Test
    void buildPhase2Variables_neitherConnection_throws() {
        assertThatThrownBy(() -> AnilistRequest.buildPhase2Variables(2, 50, 3, 4, false, false))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
