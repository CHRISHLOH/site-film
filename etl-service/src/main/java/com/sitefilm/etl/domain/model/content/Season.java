package com.sitefilm.etl.domain.model.content;

import com.sitefilm.etl.domain.model.content.DataContentTranslation;

import java.time.LocalDate;
import java.util.List;

public record Season(
        Integer seasonNumber,
        Integer episodeCount,
        LocalDate airDate,
        String name,
        String overview,
        List<DataContentTranslation> translations,
        List<Episode> episodes
) {
}