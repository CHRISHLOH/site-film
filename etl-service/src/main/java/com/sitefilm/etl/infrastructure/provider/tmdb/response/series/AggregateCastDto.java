package com.sitefilm.etl.infrastructure.provider.tmdb.response.series;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class AggregateCastDto {
    @JsonProperty("id")
    private Long id;
    @JsonProperty("name")
    private String name;
    @JsonProperty("original_name")
    private String originalName;
    @JsonProperty("gender")
    private Integer gender;
    @JsonProperty("known_for_department")
    private String knownForDepartment;
    @JsonProperty("popularity")
    private Double popularity;
    @JsonProperty("profile_path")
    private String profilePath;
    @JsonProperty("roles")
    private List<AggregateRoleDto> roles;
    @JsonProperty("total_episode_count")
    private Integer totalEpisodeCount;
    @JsonProperty("order")
    private Integer order;
}