package com.sitefilm.etl.infrastructure.provider.tmdb.response.series;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.SeriesTranslations;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.movie.PersonsInMovieResponseDto;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class SeasonDetailsResponse {
    @JsonProperty("id")
    private Long externalId;
    @JsonProperty("season_number")
    private Integer seasonNumber;
    @JsonProperty("air_date")
    private LocalDate airDate;
    @JsonProperty("name")
    private String name;
    @JsonProperty("overview")
    private String overview;
    @JsonProperty("poster_path")
    private String posterPath;
    @JsonProperty("episodes")
    private List<EpisodeDto> episodes;
    @JsonProperty("translations")
    private SeriesTranslations translations;
    @JsonProperty("credits")
    private PersonsInMovieResponseDto credits;
}
