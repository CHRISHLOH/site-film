package com.sitefilm.etl.infrastructure.provider.tmdb.validator;

import com.sitefilm.etl.application.ex.ContentValidationException;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.GenreDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.RelationshipsCountryDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.SeriesTranslations;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.AggregateCreditsDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.EpisodeDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.SeasonDetailsResponse;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.SeasonDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.SeriesDetailsResponse;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class TmdbSeriesValidator {

    public ValidatedSeries validateAndGet(SeriesDetailsResponse series, List<SeasonDetailsResponse> seasonResponses) {
        Long externalId = series.getExternalId();
        if (externalId == null) {
            throw new ContentValidationException("externalId is null");
        }
        String originalName = series.getOriginalTitle();
        String name = series.getName();
        if ((originalName == null || originalName.isBlank()) && (name == null || name.isBlank())) {
            throw new ContentValidationException("series name is null or blank");
        }
        if (originalName == null || originalName.isBlank()) {
            originalName = name;
        }
        if (name == null || name.isBlank()) {
            name = originalName;
        }
        String overview = series.getOverview();
        if (overview == null || overview.isBlank()) {
            overview = null;
        }
        String status = series.getStatus();
        if (status == null || status.isBlank()) {
            status = null;
        }
        List<GenreDto> genres = series.getGenres();
        if (genres == null || genres.isEmpty()) {
            genres = Collections.emptyList();
        }
        Set<RelationshipsCountryDto> countries = series.getCountries();
        if (countries == null || countries.isEmpty()) {
            countries = Collections.emptySet();
        }
        List<SeasonDto> seasons = series.getSeasons();
        if (seasons == null || seasons.isEmpty()) {
            seasons = Collections.emptyList();
        }
        Map<Integer, List<EpisodeDto>> episodesBySeason = collectEpisodesBySeason(seasonResponses);
        Map<Integer, SeriesTranslations> seasonTranslations = collectSeasonTranslations(seasonResponses);
        return new ValidatedSeries(
                externalId,
                originalName,
                name,
                overview,
                status,
                genres,
                countries,
                series.getFirstAirDate(),
                series.getLastAirDate(),
                series.getInProduction(),
                series.getNumberOfSeasons(),
                series.getNumberOfEpisodes(),
                seasons,
                episodesBySeason,
                series.getTranslations(),
                seasonTranslations,
                series.getAggregateCredits()
        );
    }

    private Map<Integer, List<EpisodeDto>> collectEpisodesBySeason(List<SeasonDetailsResponse> seasonResponses) {
        if (seasonResponses == null || seasonResponses.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Integer, List<EpisodeDto>> map = new HashMap<>();
        for (SeasonDetailsResponse season : seasonResponses) {
            if (season != null && season.getSeasonNumber() != null && season.getEpisodes() != null) {
                map.put(season.getSeasonNumber(), season.getEpisodes());
            }
        }
        return map;
    }

    private Map<Integer, SeriesTranslations> collectSeasonTranslations(List<SeasonDetailsResponse> seasonResponses) {
        if (seasonResponses == null || seasonResponses.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Integer, SeriesTranslations> map = new HashMap<>();
        for (SeasonDetailsResponse season : seasonResponses) {
            if (season != null && season.getSeasonNumber() != null && season.getTranslations() != null) {
                map.put(season.getSeasonNumber(), season.getTranslations());
            }
        }
        return map;
    }
}