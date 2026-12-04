package com.sitefilm.etl.infrastructure.provider.tmdb.mapper;

import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import com.sitefilm.etl.domain.service.LocaleRegistry;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.MovieTranslationDto;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.movie.DataMovieTranslationResponse;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class ContentTranslationMovieMapper extends AbstractContentTranslationMapper {

    public ContentTranslationMovieMapper(LocaleRegistry localeRegistry) {
        super(localeRegistry);
    }

    public List<DataContentTranslation> aggregate(List<MovieTranslationDto> movieTranslations,
                                                  String requestTitle,
                                                  String requestOverview) {
        List<DataContentTranslation> translations = movieTranslations.stream()
                .map(dto -> {
                    DataMovieTranslationResponse data = dto.getDataMovieTranslationList();
                    return toTranslation(dto.getIso_639_1(), dto.getIso_3166_1(),
                            data == null ? null : data.title(),
                            data == null ? null : data.description());
                })
                .flatMap(Optional::stream)
                .collect(Collectors.toCollection(ArrayList::new));
        translations.add(requestTranslation(requestTitle, requestOverview));
        return addMissingTranslations(translations);
    }
}
