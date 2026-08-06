package com.sitefilm.etl.infrastructure.provider.tmdb.response.series;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.person.PersonCastDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.person.PersonCrewDto;
import lombok.Data;

import java.util.List;

@Data
public class EpisodeCreditsDto {
    @JsonProperty("guest_stars")
    private List<PersonCastDto> guestStars;
    @JsonProperty("crew")
    private List<PersonCrewDto> crew;
}