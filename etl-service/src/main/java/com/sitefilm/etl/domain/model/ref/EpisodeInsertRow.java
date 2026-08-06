package com.sitefilm.etl.domain.model.ref;

import com.sitefilm.etl.domain.model.content.Episode;

import java.time.LocalDate;

/**
 * Flat row for one {@code episodes} insert row — pairs the season DB id with
 * the episode's own fields + the TMDB external id. Built by the persistence
 * service after season ids are resolved so the port can do a single batch
 * insert across all seasons.
 */
public record EpisodeInsertRow(
        Long seasonId,
        Integer episodeNumber,
        Integer runtime,
        LocalDate airDate,
        String episodeType,
        Long externalId
) {
    public static EpisodeInsertRow of(Long seasonId, Episode e) {
        return new EpisodeInsertRow(seasonId, e.episodeNumber(), e.runtime(), e.airDate(), e.episodeType(), e.externalId());
    }
}
