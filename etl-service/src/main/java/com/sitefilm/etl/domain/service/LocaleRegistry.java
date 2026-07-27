package com.sitefilm.etl.domain.service;

import com.sitefilm.etl.domain.model.locale.DBIso;
import com.sitefilm.etl.domain.model.locale.Iso3166;
import com.sitefilm.etl.domain.model.locale.Iso639;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class LocaleRegistry {

    private static final Map<String, String> ISO_TO_DB = Map.of(
            "ru", DBIso.ISO_RU.getCode(),
            "fr", DBIso.ISO_FR.getCode(),
            "de", DBIso.ISO_DE.getCode(),
            "es", DBIso.ISO_ES.getCode(),
            "en", DBIso.ISO_EN.getCode(),
            "ja", "ja-JP"
    );

    private static final Map<String, String> DB_TO_ISO = Map.of(
            DBIso.ISO_RU.getCode(), Iso639.ISO_639_1_RU.getCode(),
            DBIso.ISO_FR.getCode(), Iso639.ISO_639_1_FR.getCode(),
            DBIso.ISO_DE.getCode(), Iso639.ISO_639_1_DE.getCode(),
            DBIso.ISO_ES.getCode(), Iso639.ISO_639_1_ES.getCode(),
            DBIso.ISO_EN.getCode(), Iso639.ISO_639_1_US.getCode(),
            "ja-JP", "ja"
    );

    public String toDbLocale(String iso639_1) {
        String result = ISO_TO_DB.get(iso639_1);
        if (result == null) {
            throw new IllegalArgumentException(
                    "Unsupported language code: " + iso639_1 + ". Add it to LocaleRegistry.");
        }
        return result;
    }

    public String toIso639(String dbLocale) {
        String result = DB_TO_ISO.get(dbLocale);
        if (result == null) {
            throw new IllegalArgumentException(
                    "Unsupported DB locale: " + dbLocale + ". Add it to LocaleRegistry.");
        }
        return result;
    }

    public boolean supportsIso3166(String iso3166) {
        return Iso3166.LOCALES_WITHOUT_US.contains(iso3166) || "JP".equals(iso3166);
    }

    public boolean supportsIso639(String iso639) {
        return ISO_TO_DB.containsKey(iso639);
    }
}