package com.sitefilm.etl.infrastructure.provider.tmdb.response.series;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class TmdbSeriesPageResponse {
    @JsonProperty("page")
    private Integer page;
    @JsonProperty("results")
    private List<SetiesIdDto> seriesId;
}
