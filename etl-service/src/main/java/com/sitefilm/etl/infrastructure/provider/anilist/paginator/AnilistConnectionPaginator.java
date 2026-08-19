package com.sitefilm.etl.infrastructure.provider.anilist.paginator;

import com.sitefilm.etl.domain.model.provider.AnilistMediaBundle;
import com.sitefilm.etl.domain.model.provider.ConnectionCursors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class AnilistConnectionPaginator {

    private final Map<Long, ConnectionCursors> cursorsByAnimeId = new HashMap<>();
    private int charsPage = 2;
    private int staffPage = 2;

    public void init(List<AnilistMediaBundle> phase1Bundles) {
        cursorsByAnimeId.clear();
        charsPage = 2;
        staffPage = 2;
        if (phase1Bundles == null) return;
        for (AnilistMediaBundle bundle : phase1Bundles) {
            if (bundle == null || bundle.cursors() == null) continue;
            ConnectionCursors cursors = bundle.cursors();
            if (cursors.hasMore()) {
                cursorsByAnimeId.put(cursors.animeId(), cursors);
            }
        }
        log.debug("Paginator initialized: {} anime with pending connections", cursorsByAnimeId.size());
    }

    public boolean hasMore() {
        return includeChars() || includeStaff();
    }

    public boolean includeChars() {
        return cursorsByAnimeId.values().stream().anyMatch(ConnectionCursors::charactersHasNext);
    }

    public boolean includeStaff() {
        return cursorsByAnimeId.values().stream().anyMatch(ConnectionCursors::staffHasNext);
    }

    public int getCharsPage() {
        return charsPage;
    }

    public int getStaffPage() {
        return staffPage;
    }

    public Map<Long, ConnectionCursors> getCursorsByAnimeId() {
        return Collections.unmodifiableMap(cursorsByAnimeId);
    }

    public void applyResults(List<AnilistMediaBundle> results) {
        if (results == null || results.isEmpty()) {
            log.warn("Phase 2 returned empty results, finishing pagination");
            cursorsByAnimeId.clear();
            return;
        }
        boolean includeChars = includeChars();
        boolean includeStaff = includeStaff();
        for (AnilistMediaBundle result : results) {
            if (result == null || result.cursors() == null) continue;
            Long animeId = result.cursors().animeId();
            ConnectionCursors existing = cursorsByAnimeId.get(animeId);
            if (existing == null) continue;
            ConnectionCursors updated = mergeCursors(existing, result.cursors(), includeChars, includeStaff);
            cursorsByAnimeId.put(animeId, updated);
        }
        if (includeChars) {
            charsPage++;
        }
        if (includeStaff) {
            staffPage++;
        }
        removeCompleted();
    }

    private ConnectionCursors mergeCursors(ConnectionCursors existing,
                                           ConnectionCursors fresh,
                                           boolean includeChars,
                                           boolean includeStaff) {
        boolean charsHasNext = existing.charactersHasNext();
        if (includeChars) {
            if (fresh.charactersCurrentPage() < charsPage) {
                charsHasNext = false;
            } else {
                charsHasNext = fresh.charactersHasNext();
            }
        }
        boolean staffHasNext = existing.staffHasNext();
        if (includeStaff) {
            if (fresh.staffCurrentPage() < staffPage) {
                staffHasNext = false;
            } else {
                staffHasNext = fresh.staffHasNext();
            }
        }
        return new ConnectionCursors(
                existing.animeId(),
                fresh.charactersCurrentPage() > 0 ? fresh.charactersCurrentPage() : existing.charactersCurrentPage(),
                fresh.charactersLastPage() > 0 ? fresh.charactersLastPage() : existing.charactersLastPage(),
                charsHasNext,
                fresh.staffCurrentPage() > 0 ? fresh.staffCurrentPage() : existing.staffCurrentPage(),
                fresh.staffLastPage() > 0 ? fresh.staffLastPage() : existing.staffLastPage(),
                staffHasNext
        );
    }

    private void removeCompleted() {
        cursorsByAnimeId.entrySet().removeIf(entry -> !entry.getValue().hasMore());
        log.debug("Paginator after cleanup: {} anime still have pending connections",
                cursorsByAnimeId.size());
    }
}
