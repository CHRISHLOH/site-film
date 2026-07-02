package org.sitefilm.contentservice.presentation.mapper;

import org.springframework.stereotype.Component;

import org.sitefilm.contentservice.domain.content.Content;
import org.sitefilm.contentservice.domain.content.ContentTranslation;
import org.sitefilm.contentservice.domain.content.MovieDetail;
import org.sitefilm.contentservice.domain.content.SeriesDetail;
import org.sitefilm.contentservice.presentation.dto.response.MovieResponse;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class MovieResponseMapper {

    public MovieResponse toResponse(Content content) {
        MovieDetail detail = content.getMovieDetail();
        SeriesDetail series = content.getSeriesDetail();
        return new MovieResponse(
                content.getId(),
                content.getOriginalTitle(),
                content.getContentType() != null ? content.getContentType().name() : null,
                content.getStatus() != null ? content.getStatus().name() : null,
                content.getPosterUrl(),
                content.getAgeRating(),
                content.getExternalId(),
                content.getSource() != null ? content.getSource().name() : null,
                content.getCreatedAt(),
                content.getUpdatedAt(),
                detail != null ? detail.getReleaseDate() : null,
                detail != null ? detail.getDuration() : null,
                detail != null ? detail.getBudget() : null,
                detail != null ? detail.getBoxOffice() : null,
                series != null ? series.getFirstAirDate() : null,
                series != null ? series.getEndDate() : null,
                series != null ? series.getTotalSeasons() : null,
                series != null ? series.getTotalEpisodes() : null,
                series != null ? series.getAverageEpisodeDuration() : null,
                series != null ? series.getSeriesStatus() : null,
                series != null ? series.getSeriesType() : null,
                Set.copyOf(content.getGenreIds()),
                Set.copyOf(content.getCountryIds()),
                toTranslationViews(content.getTranslations())
        );
    }

    private List<MovieResponse.TranslationView> toTranslationViews(
            java.util.Set<ContentTranslation> translations) {
        if (translations == null) return List.of();
        return translations.stream()
                .map(t -> new MovieResponse.TranslationView(
                        t.getLocale(), t.getTitle(), t.getDescription(), t.getPlotSummary()))
                .collect(Collectors.toList());
    }
}