package com.sitefilm.etl.infrastructure.provider.tmdb.response.series;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.SeriesTranslations;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.person.PersonCastDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.person.PersonCrewDto;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class EpisodeDto {
    @JsonProperty("id")
    private Long externalId;
    @JsonProperty("episode_number")
    private Integer episodeNumber;
    @JsonProperty("season_number")
    private Integer seasonNumber;
    @JsonProperty("name")
    private String name;
    @JsonProperty("overview")
    private String overview;
    @JsonProperty("air_date")
    private LocalDate airDate;
    @JsonProperty("runtime")
    private Integer runtime;
    @JsonProperty("episode_type")
    private String episodeType;
    @JsonProperty("crew")
    private List<PersonCrewDto> crew;
    @JsonProperty("guest_stars")
    private List<PersonCastDto> guestStars;
    @JsonProperty("translations")
    private SeriesTranslations translations;
}