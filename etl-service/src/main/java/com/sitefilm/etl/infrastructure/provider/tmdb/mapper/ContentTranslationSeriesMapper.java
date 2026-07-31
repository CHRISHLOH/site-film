package com.sitefilm.etl.infrastructure.provider.tmdb.mapper;

import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import com.sitefilm.etl.domain.model.locale.DBIso;
import com.sitefilm.etl.domain.service.LocaleRegistry;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.SeriesDataTranslations;
import com.sitefilm.etl.infrastructure.provider.tmdb.response.SeriesTranslationsDto;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
public class ContentTranslationSeriesMapper {
    private static final Set<String> DB_LOCALES = LocaleRegistry.getDbLocalesWithoutUs();
    private static final Set<String> ISO_3166_1 = LocaleRegistry.getIso31661WithoutUs();
    private static final Set<String> ISO_639_1 = LocaleRegistry.getIso6391WithoutUs();
    private final LocaleRegistry localeRegistry;

    public ContentTranslationSeriesMapper(LocaleRegistry localeRegistry) {
        this.localeRegistry = localeRegistry;
    }

    public List<DataContentTranslation> aggregate(List<SeriesTranslationsDto> translations, String requestName, String requestOverview) {
        List<DataContentTranslation> result = new ArrayList<>();
        if (translations != null) {
            for (SeriesTranslationsDto translation : translations) {
                if (translation == null
                        || translation.getIso639() == null
                        || translation.getIso3166() == null
                        || !ISO_639_1.contains(translation.getIso639())
                        || !ISO_3166_1.contains(translation.getIso3166())) {
                    continue;
                }
                String locale = localeRegistry.locale639ToDB(translation.getIso639());
                SeriesDataTranslations data = translation.getData();
                String title = (data != null && data.getName() != null && !data.getName().isBlank())
                        ? data.getName() : null;
                String description = (data != null && data.getOverview() != null && !data.getOverview().isBlank())
                        ? data.getOverview() : null;
                result.add(new DataContentTranslation(locale, title, description, null));
            }
        }
        result.add(requestTranslation(requestName, requestOverview));
        return addMissingTranslations(result);
    }

    private List<DataContentTranslation> addMissingTranslations(List<DataContentTranslation> translations) {
        Set<String> existingLocales = translations.stream()
                .map(DataContentTranslation::locale)
                .collect(Collectors.toSet());
        List<DataContentTranslation> missing = DB_LOCALES.stream()
                .filter(locale -> !existingLocales.contains(locale))
                .map(locale -> new DataContentTranslation(locale, null, null, null))
                .toList();
        return Stream.concat(translations.stream(), missing.stream()).toList();
    }

    private DataContentTranslation requestTranslation(String requestName, String requestOverview) {
        String title = requestName != null && !requestName.isBlank() ? requestName : null;
        String description = requestOverview != null && !requestOverview.isBlank() ? requestOverview : null;
        return new DataContentTranslation(DBIso.ISO_EN.getCode(), title, description, null);
    }
}