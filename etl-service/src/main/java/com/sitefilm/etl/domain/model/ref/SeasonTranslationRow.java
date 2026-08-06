package com.sitefilm.etl.domain.model.ref;

import com.sitefilm.etl.domain.model.content.DataContentTranslation;

/**
 * Flat row for one {@code season_translations} insert row — pairs a season
 * DB id with its translation payload. Built by the persistence service after
 * season ids are resolved so the port can do a single batch insert across
 * all seasons.
 */
public record SeasonTranslationRow(
        Long seasonId,
        String locale,
        String title,
        String description
) {
    public static SeasonTranslationRow of(Long seasonId, DataContentTranslation t) {
        return new SeasonTranslationRow(seasonId, t.locale(), t.title(), t.description());
    }
}