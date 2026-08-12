package com.sitefilm.etl.infrastructure.provider.tmdb.mapper;

import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import com.sitefilm.etl.domain.model.person.DataPersonTranslation;

import java.util.List;

public final class TranslationTestSupport {

    private TranslationTestSupport() {
    }

    public static DataContentTranslation findContentByLocale(List<DataContentTranslation> list, String locale) {
        return list.stream()
                .filter(t -> locale.equals(t.locale()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Locale " + locale + " not found"));
    }

    public static DataPersonTranslation findPersonByLocale(List<DataPersonTranslation> list, String locale) {
        return list.stream()
                .filter(t -> locale.equals(t.getLocale()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Locale " + locale + " not found"));
    }
}