package com.sitefilm.etl.domain.model.content;

import com.sitefilm.etl.domain.model.content.enums.ContentStatus;
import com.sitefilm.etl.domain.model.enums.SeriesType;

import java.time.LocalDate;
import java.util.List;

public record SeriesDetails(
        Integer numberOfSeasons,
        Integer numberOfEpisodes,
        LocalDate firstAirDate,
        LocalDate lastAirDate,
        ContentStatus seriesStatus,
        SeriesType type,
        Integer averageEpisodeDuration,
        List<Season> seasons
) implements Details {
}
