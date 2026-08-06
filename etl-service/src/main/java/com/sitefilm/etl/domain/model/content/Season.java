package com.sitefilm.etl.domain.model.content;

import java.time.LocalDate;
import java.util.List;

public record Season(
        Integer seasonNumber,
        Integer episodeCount,
        LocalDate airDate,
        String name,
        String overview,
        String posterUrl,
        List<DataContentTranslation> translations,
        List<Episode> episodes
) {
}
