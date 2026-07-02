package org.sitefilm.contentservice.application.dto.person;

import java.time.LocalDate;
import java.util.Set;

import org.sitefilm.contentservice.application.dto.dictionary.CareerDto;
import org.sitefilm.contentservice.application.dto.movie.MovieSummaryDto;

public record PersonDetailsDto(
        Long id,
        String name,
        String originalName,
        String biography,
        LocalDate birthDate,
        LocalDate deathDate,
        String gender,
        String photoUrl,
        String birthPlace,
        Set<CareerDto> careers,
        Set<MovieSummaryDto> filmography
) {}
