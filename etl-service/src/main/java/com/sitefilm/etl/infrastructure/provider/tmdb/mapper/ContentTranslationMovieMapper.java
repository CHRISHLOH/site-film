package com.sitefilm.etl.infrastructure.provider.tmdb.mapper;

import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import com.sitefilm.etl.domain.service.LocaleRegistry;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.MovieTranslationDto;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class ContentTranslationMovieMapper extends AbstractContentTranslationMapper {

    public ContentTranslationMovieMapper(LocaleRegistry localeRegistry) {
        super(localeRegistry);
    }

    public List<DataContentTranslation> aggregate(List<MovieTranslationDto> movieTranslations,
                                                  String requestTitle,
                                                  String requestBiography) {
        List<DataContentTranslation> translations = movieTranslations.stream()
                .filter(dto -> ISO_639_1.contains(dto.getIso_639_1())
                        && ISO_3166_1.contains(dto.getIso_3166_1()))
                .map(translation -> {
                    String locale = localeRegistry.locale639ToDB(translation.getIso_639_1());
                    String resultTitle = translation.getDataMovieTranslationList().title() != null
                            && !translation.getDataMovieTranslationList().title().isBlank()
                            ? translation.getDataMovieTranslationList().title() : null;
                    String resultDescription = translation.getDataMovieTranslationList().description() != null
                            && !translation.getDataMovieTranslationList().description().isBlank()
                            ? translation.getDataMovieTranslationList().description() : null;
                    return new DataContentTranslation(locale, resultTitle, resultDescription, null);
                })
                .collect(Collectors.toCollection(ArrayList::new));
        translations.add(requestTranslation(requestTitle, requestBiography));
        return addMissingTranslations(translations);
    }
}
