package com.sitefilm.etl.infrastructure.provider.tmdb.validator;

import com.sitefilm.etl.application.ex.ContentValidationException;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.SeriesTranslations;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.movie.PersonsInMovieResponseDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.EpisodeDetailsResponse;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.EpisodeDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.SeasonDetailsResponse;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.SeasonDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.SeriesDetailsResponse;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;

@Component
public class TmdbSeriesValidator {

    public ValidatedSeries validateAndGet(SeriesDetailsResponse series,
                                          List<SeasonDetailsResponse> seasonResponses,
                                          Map<Long, EpisodeDetailsResponse> episodeDetails) {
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
        return new ValidatedSeries(
                externalId,
                originalName,
                name,
                series.getOverview(),
                series.getStatus(),
                Objects.requireNonNullElseGet(series.getGenres(), Collections::emptyList),
                Objects.requireNonNullElseGet(series.getCountries(), Collections::emptySet),
                series.getFirstAirDate(),
                series.getLastAirDate(),
                series.getType(),
                series.getNumberOfSeasons(),
                series.getNumberOfEpisodes(),
                Objects.requireNonNullElseGet(series.getSeasons(), Collections::emptyList),
                collectBySeasonNumber(seasonResponses, s -> s.getEpisodes() != null ? s.getEpisodes() : Collections.emptyList()),
                Objects.requireNonNullElseGet(series.getLanguages(), Collections::emptySet),
                series.getTranslations(),
                collectBySeasonNumber(seasonResponses, SeasonDetailsResponse::getTranslations),
                series.getCredits(),
                collectBySeasonNumber(seasonResponses, SeasonDetailsResponse::getCredits),
                Objects.requireNonNullElseGet(episodeDetails, Collections::emptyMap),
                collectEpisodeSeasonNumbers(seasonResponses)
        );
    }

    private <V> Map<Integer, V> collectBySeasonNumber(List<SeasonDetailsResponse> seasonResponses,
                                                       Function<SeasonDetailsResponse, V> extractor) {
        if (seasonResponses == null || seasonResponses.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Integer, V> map = new HashMap<>();
        for (SeasonDetailsResponse season : seasonResponses) {
            if (season == null || season.getSeasonNumber() == null) continue;
            V value = extractor.apply(season);
            if (value != null) {
                map.put(season.getSeasonNumber(), value);
            }
        }
        return map;
    }

    private Map<Long, Integer> collectEpisodeSeasonNumbers(List<SeasonDetailsResponse> seasonResponses) {
        if (seasonResponses == null || seasonResponses.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, Integer> map = new HashMap<>();
        for (SeasonDetailsResponse season : seasonResponses) {
            if (season == null || season.getSeasonNumber() == null || season.getEpisodes() == null) continue;
            for (EpisodeDto episode : season.getEpisodes()) {
                if (episode.getExternalId() != null) {
                    map.put(episode.getExternalId(), season.getSeasonNumber());
                }
            }
        }
        return map;
    }
}