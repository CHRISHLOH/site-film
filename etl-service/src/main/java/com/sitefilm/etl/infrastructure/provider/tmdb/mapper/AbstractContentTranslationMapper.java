package com.sitefilm.etl.infrastructure.provider.tmdb.mapper;

import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import com.sitefilm.etl.domain.model.locale.DBIso;
import com.sitefilm.etl.domain.service.LocaleRegistry;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public abstract class AbstractContentTranslationMapper {

    protected static final Set<String> DB_LOCALES = LocaleRegistry.getDbLocalesWithoutUs();
    protected static final Set<String> ISO_3166_1 = LocaleRegistry.getIso31661WithoutUs();
    protected static final Set<String> ISO_639_1 = LocaleRegistry.getIso6391WithoutUs();

    protected final LocaleRegistry localeRegistry;

    protected AbstractContentTranslationMapper(LocaleRegistry localeRegistry) {
        this.localeRegistry = localeRegistry;
    }

    protected List<DataContentTranslation> addMissingTranslations(List<DataContentTranslation> translations) {
        Set<String> existingLocales = translations.stream()
                .map(DataContentTranslation::locale)
                .collect(Collectors.toSet());
        List<DataContentTranslation> missing = DB_LOCALES.stream()
                .filter(locale -> !existingLocales.contains(locale))
                .map(locale -> new DataContentTranslation(locale, null, null, null))
                .toList();
        return Stream.concat(translations.stream(), missing.stream()).toList();
    }

    protected Optional<DataContentTranslation> toTranslation(String iso639, String iso3166, String title, String description) {
        if (!ISO_639_1.contains(iso639) || !ISO_3166_1.contains(iso3166)) {
            return Optional.empty();
        }
        String t = title != null && !title.isBlank() ? title : null;
        String d = description != null && !description.isBlank() ? description : null;
        return Optional.of(new DataContentTranslation(localeRegistry.locale639ToDB(iso639), t, d, null));
    }

    protected DataContentTranslation requestTranslation(String title, String description) {
        String t = title != null && !title.isBlank() ? title : null;
        String d = description != null && !description.isBlank() ? description : null;
        return new DataContentTranslation(DBIso.ISO_EN.getCode(), t, d, null);
    }
}
