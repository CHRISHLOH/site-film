package org.sitefilm.contentservice.application.dto.movie;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.sitefilm.contentservice.application.dto.dictionary.CountryDto;
import org.sitefilm.contentservice.application.dto.dictionary.GenreDto;

public record MovieDetailsDto(
        Long id,
        String title,
        String originalTitle,
        String description,
        String plotSummary,
        String posterUrl,
        LocalDate releaseDate,
        Short duration,
        String status,
        String ageRating,
        BigDecimal rating,
        Set<GenreDto> genres,
        Set<CountryDto> countries,
        List<MoviePersonDto> persons,
        ContentStatisticsDto statistics
) {}
