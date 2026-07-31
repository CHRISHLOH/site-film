package com.sitefilm.etl.infrastructure.provider.tmdb.mapper;

import com.sitefilm.etl.domain.model.locale.DBIso;
import com.sitefilm.etl.domain.service.LocaleRegistry;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.MovieTranslationDto;
import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
public class ContentTranslationMovieMapper {
    private static final Set<String> LOCALES = LocaleRegistry.getDbLocalesWithoutUs();
    private static final Set<String> iso_3166_1 = LocaleRegistry.getIso31661WithoutUs();
    private static final Set<String> iso_639_1 = LocaleRegistry.getIso6391WithoutUs();
    private final LocaleRegistry localeRegistry;

    public ContentTranslationMovieMapper(LocaleRegistry localeRegistry) {
        this.localeRegistry = localeRegistry;
    }

    public List<DataContentTranslation> aggregate(List<MovieTranslationDto> movieTranslations, String requestTitle, String requestBiography) {
        List<DataContentTranslation> translations = movieTranslations.stream().filter(movieTranslationDto ->
                iso_639_1.contains(movieTranslationDto.getIso_639_1()) && iso_3166_1.contains(movieTranslationDto.getIso_3166_1())
        ).map(translation -> {
                    String locale = localeRegistry.locale639ToDB(translation.getIso_639_1());
                    String resultTitle = translation.getDataMovieTranslationList().title() != null && !translation.getDataMovieTranslationList().title().isBlank()
                            ? translation.getDataMovieTranslationList().title() : null;
                    String resultDescription = translation.getDataMovieTranslationList().description() != null && !translation.getDataMovieTranslationList().description().isBlank()
                            ? translation.getDataMovieTranslationList().description() : null;
                    return new DataContentTranslation(
                            locale,
                            resultTitle,
                            resultDescription,
                            null
                    );
                }
        ).collect(Collectors.toList());
        translations.add(addRequestTranslation(requestTitle, requestBiography));
        return addMissingTranslations(translations);
    }

    private List<DataContentTranslation> addMissingTranslations(List<DataContentTranslation> translations) {
        Set<String> existingLocales = translations.stream()
                .map(DataContentTranslation::locale)
                .collect(Collectors.toSet());
        List<DataContentTranslation> missing = LOCALES.stream()
                .filter(locale -> !existingLocales.contains(locale))
                .map(locale -> new DataContentTranslation(locale, null, null, null))
                .toList();
        return Stream.concat(translations.stream(), missing.stream())
                .toList();
    }

    private DataContentTranslation addRequestTranslation(String requestTitle, String requestDescription) {
        String title = requestTitle != null && !requestTitle.isBlank() ? requestTitle : null;
        String description = requestDescription != null && !requestDescription.isBlank() ? requestDescription : null;
        return new DataContentTranslation(DBIso.ISO_EN.getCode(), title, description, null);
    }
}
