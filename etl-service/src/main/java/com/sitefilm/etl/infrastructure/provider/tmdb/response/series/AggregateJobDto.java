package com.sitefilm.etl.infrastructure.provider.tmdb.response.series;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class AggregateJobDto {
    @JsonProperty("credit_id")
    private String creditId;
    @JsonProperty("job")
    private String job;
    @JsonProperty("department")
    private String department;
    @JsonProperty("episode_count")
    private Integer episodeCount;
}