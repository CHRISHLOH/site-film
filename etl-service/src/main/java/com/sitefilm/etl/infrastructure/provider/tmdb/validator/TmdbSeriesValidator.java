package com.sitefilm.etl.infrastructure.provider.tmdb.validator;

import com.sitefilm.etl.application.ex.ContentValidationException;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.EpisodeDetailsResponse;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.SeasonDetailsResponse;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.series.SeriesDetailsResponse;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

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
                Objects.requireNonNullElseGet(series.getEpisodeRunTime(), Collections::emptyList),
                Objects.requireNonNullElseGet(series.getLanguages(), Collections::emptySet),
                series.getTranslations(),
                collectSeasonDetails(seasonResponses),
                series.getCredits(),
                Objects.requireNonNullElseGet(episodeDetails, Collections::emptyMap),
                series.getPosterPath(),
                series.getContentRatings(),
                series.getOriginalLanguage()
        );
    }

    private Map<Integer, SeasonDetailsResponse> collectSeasonDetails(List<SeasonDetailsResponse> seasonResponses) {
        if (seasonResponses == null || seasonResponses.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Integer, SeasonDetailsResponse> map = new HashMap<>();
        for (SeasonDetailsResponse season : seasonResponses) {
            if (season == null || season.getSeasonNumber() == null) continue;
            map.put(season.getSeasonNumber(), season);
        }
        return map;
    }
}
