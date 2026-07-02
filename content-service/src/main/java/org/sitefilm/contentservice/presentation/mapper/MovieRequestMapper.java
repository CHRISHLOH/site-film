package org.sitefilm.contentservice.presentation.mapper;

import org.springframework.stereotype.Component;

import org.sitefilm.contentservice.application.dto.content.CreateMovieCommand;
import org.sitefilm.contentservice.application.dto.content.UpdateMovieCommand;
import org.sitefilm.contentservice.domain.enums.ContentStatus;
import org.sitefilm.contentservice.domain.enums.ContentType;
import org.sitefilm.contentservice.domain.enums.Source;
import org.sitefilm.contentservice.presentation.dto.request.CreateMovieRequest;
import org.sitefilm.contentservice.presentation.dto.request.UpdateMovieRequest;

import java.util.List;

@Component
public class MovieRequestMapper {

    public CreateMovieCommand toCreateCommand(CreateMovieRequest req) {
        return new CreateMovieCommand(
                req.originalTitle(),
                parseEnum(req.contentType(), ContentType.class),
                req.posterUrl(),
                req.status() == null || req.status().isBlank() ? null
                        : parseEnum(req.status(), ContentStatus.class),
                req.ageRating(),
                req.externalId(),
                req.source() == null || req.source().isBlank() ? null
                        : parseEnum(req.source(), Source.class),
                toTranslationInputs(req.translations()),
                toMovieDetailInput(req.movieDetail()),
                toSeriesDetailInput(req.seriesDetail()),
                req.genreIds(),
                req.countryIds()
        );
    }

    public UpdateMovieCommand toUpdateCommand(UpdateMovieRequest req) {
        return new UpdateMovieCommand(
                req.originalTitle(),
                parseEnum(req.contentType(), ContentType.class),
                req.posterUrl(),
                req.status() == null || req.status().isBlank() ? null
                        : parseEnum(req.status(), ContentStatus.class),
                req.ageRating(),
                req.externalId(),
                req.source() == null || req.source().isBlank() ? null
                        : parseEnum(req.source(), Source.class),
                toTranslationInputs(req.translations()),
                toMovieDetailInput(req.movieDetail()),
                toSeriesDetailInput(req.seriesDetail()),
                req.genreIds(),
                req.countryIds()
        );
    }

    private List<CreateMovieCommand.ContentTranslationInput> toTranslationInputs(
            List<CreateMovieRequest.TranslationInput> inputs) {
        if (inputs == null) return null;
        return inputs.stream()
                .map(i -> new CreateMovieCommand.ContentTranslationInput(
                        i.locale(), i.title(), i.description(), i.plotSummary()))
                .toList();
    }

    private CreateMovieCommand.MovieDetailInput toMovieDetailInput(CreateMovieRequest.MovieDetailInput input) {
        if (input == null) return null;
        return new CreateMovieCommand.MovieDetailInput(
                input.budget(), input.boxOffice(), input.duration(), input.releaseDate());
    }

    private CreateMovieCommand.SeriesDetailInput toSeriesDetailInput(CreateMovieRequest.SeriesDetailInput input) {
        if (input == null) return null;
        return new CreateMovieCommand.SeriesDetailInput(
                input.firstAirDate(), input.totalSeasons(), input.totalEpisodes(),
                input.averageEpisodeDuration(), input.endDate(),
                input.seriesStatus(), input.seriesType());
    }

    private <E extends Enum<E>> E parseEnum(String value, Class<E> type) {
        if (value == null || value.isBlank()) return null;
        try {
            return Enum.valueOf(type, value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Unknown " + type.getSimpleName() + " value: " + value);
        }
    }
}