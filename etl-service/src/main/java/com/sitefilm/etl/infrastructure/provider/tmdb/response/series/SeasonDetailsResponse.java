package com.sitefilm.etl.infrastructure.provider.tmdb.response.series;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.SeriesTranslations;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.movie.PersonsInMovieResponseDto;
import lombok.Data;

import java.util.List;

@Data
public class SeasonDetailsResponse {
    @JsonProperty("season_number")
    private Integer seasonNumber;
    @JsonProperty("episodes")
    private List<EpisodeDto> episodes;
    @JsonProperty("translations")
    private SeriesTranslations translations;
    @JsonProperty("credits")
    private PersonsInMovieResponseDto credits;
}