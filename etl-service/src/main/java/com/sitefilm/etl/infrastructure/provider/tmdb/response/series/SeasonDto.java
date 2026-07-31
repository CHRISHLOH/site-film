package com.sitefilm.etl.infrastructure.provider.tmdb.response.series;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDate;

@Data
public class SeasonDto {
    @JsonProperty("season_number")
    private Integer seasonNumber;
    @JsonProperty("episode_count")
    private Integer episodeCount;
    @JsonProperty("air_date")
    private LocalDate airDate;
    @JsonProperty("name")
    private String name;
    @JsonProperty("overview")
    private String overview;
}