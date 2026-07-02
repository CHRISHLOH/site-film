package org.sitefilm.contentservice.presentation.mapper;

import org.mapstruct.Mapper;
import org.sitefilm.contentservice.application.dto.season.CreateSeasonCommand;
import org.sitefilm.contentservice.application.dto.season.UpdateSeasonCommand;
import org.sitefilm.contentservice.presentation.dto.request.SeasonRequest;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SeasonRequestMapper {

    CreateSeasonCommand toCreateCommand(SeasonRequest request);

    default UpdateSeasonCommand toUpdateCommand(SeasonRequest request) {
        if (request == null) return null;
        return new UpdateSeasonCommand(
                request.seasonNumber(),
                request.posterUrl(),
                request.releaseDate(),
                request.episodesCount(),
                toSeasonTranslations(request.translations()),
                toEpisodes(request.episodes())
        );
    }

    default List<CreateSeasonCommand.SeasonTranslationInput> toSeasonTranslations(
            List<SeasonRequest.SeasonTranslationInput> inputs) {
        if (inputs == null) return null;
        return inputs.stream()
                .map(i -> new CreateSeasonCommand.SeasonTranslationInput(i.locale(), i.title(), i.description()))
                .toList();
    }

    default List<CreateSeasonCommand.EpisodeInput> toEpisodes(List<SeasonRequest.EpisodeInput> inputs) {
        if (inputs == null) return null;
        return inputs.stream()
                .map(i -> new CreateSeasonCommand.EpisodeInput(
                        i.episodeNumber(), i.durationMinutes(), i.airDate(),
                        toEpisodeTranslations(i.translations())))
                .toList();
    }

    default List<CreateSeasonCommand.EpisodeTranslationInput> toEpisodeTranslations(
            List<SeasonRequest.TitleTranslationInput> inputs) {
        if (inputs == null) return null;
        return inputs.stream()
                .map(i -> new CreateSeasonCommand.EpisodeTranslationInput(
                        i.locale(), i.title(), i.description(), i.plotSummary()))
                .toList();
    }
}