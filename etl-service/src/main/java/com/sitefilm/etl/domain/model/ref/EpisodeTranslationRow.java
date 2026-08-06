package com.sitefilm.etl.domain.model.ref;

import com.sitefilm.etl.domain.model.content.DataContentTranslation;

public record EpisodeTranslationRow(
        Long episodeId,
        String locale,
        String title,
        String description,
        String plotSummary
) {
    public static EpisodeTranslationRow of(Long episodeId, DataContentTranslation t) {
        return new EpisodeTranslationRow(episodeId, t.locale(), t.title(), t.description(), t.plotSummary());
    }
}