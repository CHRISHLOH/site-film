package com.sitefilm.etl.infrastructure.provider.tmdb.response.series;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.CreditsResponseDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.GenreDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.RelationshipsCountryDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.SeriesTranslations;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Getter
@Setter
public class SeriesDetailsResponse {
    @JsonProperty("id")
    private Long externalId;
    @JsonProperty("original_name")
    private String originalTitle;
    @JsonProperty("name")
    private String name;
    @JsonProperty("overview")
    private String overview;
    @JsonProperty("status")
    private String status;
    @JsonProperty("poster_path")
    private String posterPath;
    @JsonProperty("genres")
    private List<GenreDto> genres;
    @JsonProperty("production_countries")
    private Set<RelationshipsCountryDto> countries;
    @JsonProperty("first_air_date")
    private LocalDate firstAirDate;
    @JsonProperty("last_air_date")
    private LocalDate lastAirDate;
    @JsonProperty("type")
    private String type;
    @JsonProperty("number_of_seasons")
    private Integer numberOfSeasons;
    @JsonProperty("number_of_episodes")
    private Integer numberOfEpisodes;
    @JsonProperty("seasons")
    private List<SeasonDto> seasons;
    @JsonProperty("episode_run_time")
    private List<Integer> episodeRunTime;
    @JsonProperty("translations")
    private SeriesTranslations translations;
    @JsonProperty("languages")
    private Set<String> languages;
    @JsonProperty("credits")
    private CreditsResponseDto credits;
    @JsonProperty("content_ratings")
    private ContentRatingsResponse contentRatings;
    @JsonProperty("original_language")
    private String originalLanguage;
}