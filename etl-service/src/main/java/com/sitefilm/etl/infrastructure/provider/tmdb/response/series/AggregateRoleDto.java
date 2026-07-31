package com.sitefilm.etl.infrastructure.provider.tmdb.response.series;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class AggregateRoleDto {
    @JsonProperty("credit_id")
    private String creditId;
    @JsonProperty("character")
    private String character;
    @JsonProperty("episode_count")
    private Integer episodeCount;
}