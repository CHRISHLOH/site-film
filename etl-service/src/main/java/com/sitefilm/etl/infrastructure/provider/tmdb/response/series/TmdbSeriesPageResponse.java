package com.sitefilm.etl.infrastructure.provider.tmdb.response.series;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.ContentIdDto;
import lombok.Data;

import java.util.List;

@Data
public class TmdbSeriesPageResponse {
    @JsonProperty("page")
    private Integer page;
    @JsonProperty("results")
    private List<ContentIdDto> results;
}
