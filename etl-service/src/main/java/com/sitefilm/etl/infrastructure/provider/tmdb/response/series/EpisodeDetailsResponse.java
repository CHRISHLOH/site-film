package com.sitefilm.etl.infrastructure.provider.tmdb.response.series;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.SeriesTranslations;
import lombok.Data;

import java.time.LocalDate;

@Data
public class EpisodeDetailsResponse {
    @JsonProperty("id")
    private Long externalId;
    @JsonProperty("episode_number")
    private Integer episodeNumber;
    @JsonProperty("season_number")
    private Integer seasonNumber;
    @JsonProperty("name")
    private String name;
    @JsonProperty("overview")
    private String overview;
    @JsonProperty("air_date")
    private LocalDate airDate;
    @JsonProperty("runtime")
    private Integer runtime;
    @JsonProperty("credits")
    private EpisodeCreditsDto credits;
    @JsonProperty("translations")
    private SeriesTranslations translations;
}