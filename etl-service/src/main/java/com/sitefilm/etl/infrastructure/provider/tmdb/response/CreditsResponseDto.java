package com.sitefilm.etl.infrastructure.provider.tmdb.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.person.PersonCastDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.person.PersonCrewDto;
import lombok.*;

import java.util.Collections;
import java.util.List;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CreditsResponseDto {
    @JsonProperty("cast")
    private List<PersonCastDto> cast = Collections.emptyList();
    @JsonProperty("crew")
    private List<PersonCrewDto> crew = Collections.emptyList();
}