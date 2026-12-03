package com.sitefilm.etl.infrastructure.provider.tmdb.validator;

import com.sitefilm.etl.infrastructure.provider.tmdb.response.GenreDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.RelationshipsCountryDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.SeriesTranslations;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.CreditsResponseDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.ContentRatingsResponse;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.EpisodeDetailsResponse;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.SeasonDetailsResponse;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

public record ValidatedSeries(
        Long externalId,
        String originalName,
        String name,
        String overview,
        String status,
        List<GenreDto> genres,
        Set<RelationshipsCountryDto> countries,
        LocalDate firstAirDate,
        LocalDate lastAirDate,
        String type,
        Integer numberOfSeasons,
        Integer numberOfEpisodes,
        List<Integer> episodeRunTime,
        Set<String> languages,
        SeriesTranslations seriesTranslations,
        Map<Integer, SeasonDetailsResponse> seasonDetails,
        CreditsResponseDto seriesCredits,
        Map<Long, EpisodeDetailsResponse> episodeDetails,
        String posterPath,
        ContentRatingsResponse contentRatings,
        String originalLanguage
) {
}
