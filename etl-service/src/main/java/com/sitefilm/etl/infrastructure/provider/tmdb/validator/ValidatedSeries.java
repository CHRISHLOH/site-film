package com.sitefilm.etl.infrastructure.provider.tmdb.validator;

import com.sitefilm.etl.infrastructure.provider.tmdb.response.GenreDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.RelationshipsCountryDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.SeriesTranslations;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.movie.PersonsInMovieResponseDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.EpisodeDetailsResponse;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.EpisodeDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.SeasonDto;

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
        List<SeasonDto> seasons,
        Map<Integer, List<EpisodeDto>> episodesBySeason,
        Set<String> languages,
        SeriesTranslations seriesTranslations,
        Map<Integer, SeriesTranslations> seasonTranslations,
        PersonsInMovieResponseDto seriesCredits,
        Map<Integer, PersonsInMovieResponseDto> seasonCredits,
        Map<Long, EpisodeDetailsResponse> episodeDetails,
        Map<Long, Integer> episodeSeasonNumber
) {
}