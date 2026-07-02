package org.sitefilm.contentservice.application.dto.movie;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import org.sitefilm.contentservice.application.dto.dictionary.GenreDto;

public record MovieSummaryDto(
        Long id,
        String title,
        String originalTitle,
        String posterUrl,
        LocalDate releaseDate,
        Short duration,
        BigDecimal rating,
        Set<GenreDto> genres
) {}
