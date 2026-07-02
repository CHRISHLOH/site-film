package org.sitefilm.contentservice.application.dto.movie;

import java.math.BigDecimal;

public record ContentStatisticsDto(
        Long votesCount,
        BigDecimal averageRating,
        BigDecimal imdbRating,
        BigDecimal kinopoiskRating
) {}
