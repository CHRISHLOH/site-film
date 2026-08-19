package com.sitefilm.etl.infrastructure.provider.anilist.client.request;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AnilistRequestTest {

    @Test
    void buildPhase1Query_containsAllFragments() {
        String query = AnilistRequest.buildPhase1Query();
        assertThat(query).contains("Page(page: $page, perPage: $perPage)");
        assertThat(query).contains("characters(");
        assertThat(query).contains("staff(");
        assertThat(query).contains("relations");
        assertThat(query).contains("studios(isMain: true)");
        assertThat(query).contains("tags");
        assertThat(query).contains("page: 1");
        assertThat(query).doesNotContain("$charsPage");
        assertThat(query).doesNotContain("$staffPage");
    }

    @Test
    void buildPhase1Query_matchesAnimeQuery() {
        assertThat(AnilistRequest.buildPhase1Query()).isEqualTo(AnilistRequest.ANIME_QUERY);
    }

    @Test
    void buildPhase2Query_bothConnections_includesIdAndBothConnections() {
        String query = AnilistRequest.buildPhase2Query(true, true);
        assertThat(query).contains("id");
        assertThat(query).contains("characters(");
        assertThat(query).contains("staff(");
        assertThat(query).contains("$charsPage");
        assertThat(query).contains("$staffPage");
        assertThat(query).doesNotContain("relations");
        assertThat(query).doesNotContain("studios(isMain");
    }

    @Test
    void buildPhase2Query_onlyChars_includesCharsExcludesStaff() {
        String query = AnilistRequest.buildPhase2Query(true, false);
        assertThat(query).contains("characters(");
        assertThat(query).contains("$charsPage");
        assertThat(query).doesNotContain("staff(");
    }

    @Test
    void buildPhase2Query_onlyStaff_includesStaffExcludesChars() {
        String query = AnilistRequest.buildPhase2Query(false, true);
        assertThat(query).contains("staff(");
        assertThat(query).contains("$staffPage");
        assertThat(query).doesNotContain("characters(");
    }

    @Test
    void buildPhase2Query_neitherConnection_throws() {
        assertThatThrownBy(() -> AnilistRequest.buildPhase2Query(false, false))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void buildPhase2Query_doesNotIncludeMediaFields() {
        String query = AnilistRequest.buildPhase2Query(true, true);
        assertThat(query).doesNotContain("description");
        assertThat(query).doesNotContain("coverImage");
        assertThat(query).doesNotContain("bannerImage");
        assertThat(query).doesNotContain("genres");
    }
}
