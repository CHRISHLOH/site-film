package com.sitefilm.etl.domain.model.ref;

import com.sitefilm.etl.domain.model.content.Episode;

import java.time.LocalDate;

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
