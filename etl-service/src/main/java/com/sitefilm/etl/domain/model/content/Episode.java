package com.sitefilm.etl.domain.model.content;

import java.time.LocalDate;
import java.util.List;

public record Episode(
        Long externalId,
        Integer episodeNumber,
        Integer seasonNumber,
        String name,
        String overview,
        LocalDate airDate,
        Integer runtime,
        String episodeType,
        List<EpisodeCredit> credits,
        List<DataContentTranslation> translations
) {
}