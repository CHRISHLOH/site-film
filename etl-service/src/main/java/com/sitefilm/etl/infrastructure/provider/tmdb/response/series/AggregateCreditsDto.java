package com.sitefilm.etl.infrastructure.provider.tmdb.response.series;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class AggregateCreditsDto {
    @JsonProperty("cast")
    private List<AggregateCastDto> cast;
    @JsonProperty("crew")
    private List<AggregateCrewDto> crew;
}