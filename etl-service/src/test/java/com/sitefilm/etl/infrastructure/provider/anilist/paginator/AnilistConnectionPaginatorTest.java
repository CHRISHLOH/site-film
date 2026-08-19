package com.sitefilm.etl.infrastructure.provider.anilist.paginator;

import com.sitefilm.etl.domain.model.provider.AnilistMediaBundle;
import com.sitefilm.etl.domain.model.provider.ConnectionCursors;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AnilistConnectionPaginatorTest {

    private final AnilistConnectionPaginator paginator = new AnilistConnectionPaginator();

    private AnilistMediaBundle bundle(Long animeId, boolean charsHasNext, boolean staffHasNext) {
        ConnectionCursors cursors = new ConnectionCursors(
                animeId, 1, 5, charsHasNext, 1, 3, staffHasNext);
        return new AnilistMediaBundle(null, null, null, null, null, null, cursors);
    }

    @Test
    void init_keepsOnlyBundlesWithPendingConnections() {
        List<AnilistMediaBundle> bundles = List.of(
                bundle(1L, true, true),
                bundle(2L, false, true),
                bundle(3L, false, false)
        );
        paginator.init(bundles);
        assertThat(paginator.getCursorsByAnimeId()).containsOnlyKeys(1L, 2L);
        assertThat(paginator.hasMore()).isTrue();
    }

    @Test
    void init_emptyBundles_noMore() {
        paginator.init(List.of());
        assertThat(paginator.hasMore()).isFalse();
    }

    @Test
    void includeCharsAndStaff_trueWhenAnyHasNext() {
        paginator.init(List.of(
                bundle(1L, true, false),
                bundle(2L, false, true)
        ));
        assertThat(paginator.includeChars()).isTrue();
        assertThat(paginator.includeStaff()).isTrue();
    }

    @Test
    void applyResults_removesCompletedAnime() {
        paginator.init(List.of(
                bundle(1L, true, false),
                bundle(2L, true, false)
        ));
        ConnectionCursors updated1 = new ConnectionCursors(1L, 3, 5, false, 1, 1, false);
        ConnectionCursors updated2 = new ConnectionCursors(2L, 3, 5, true, 1, 1, false);
        List<AnilistMediaBundle> results = List.of(
                new AnilistMediaBundle(null, null, null, null, null, null, updated1),
                new AnilistMediaBundle(null, null, null, null, null, null, updated2)
        );
        paginator.applyResults(results);
        assertThat(paginator.getCursorsByAnimeId()).containsOnlyKeys(2L);
        assertThat(paginator.hasMore()).isTrue();
    }

    @Test
    void applyResults_detectsWrappedFirstPage_andMarksCompleted() {
        paginator.init(List.of(bundle(1L, true, false)));
        ConnectionCursors wrapped = new ConnectionCursors(1L, 1, 5, true, 1, 1, false);
        List<AnilistMediaBundle> results = List.of(
                new AnilistMediaBundle(null, null, null, null, null, null, wrapped)
        );
        paginator.applyResults(results);
        assertThat(paginator.getCursorsByAnimeId()).doesNotContainKey(1L);
        assertThat(paginator.hasMore()).isFalse();
    }

    @Test
    void getCharsPage_startsAt2() {
        paginator.init(List.of(bundle(1L, true, true)));
        assertThat(paginator.getCharsPage()).isEqualTo(2);
        assertThat(paginator.getStaffPage()).isEqualTo(2);
    }

    @Test
    void applyResults_incrementsPageCounters() {
        paginator.init(List.of(bundle(1L, true, true)));
        ConnectionCursors updated = new ConnectionCursors(1L, 2, 5, true, 2, 3, true);
        paginator.applyResults(List.of(
                new AnilistMediaBundle(null, null, null, null, null, null, updated)
        ));
        assertThat(paginator.getCharsPage()).isEqualTo(3);
        assertThat(paginator.getStaffPage()).isEqualTo(3);
    }
}
