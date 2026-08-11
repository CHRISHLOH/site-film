package com.sitefilm.etl.domain.service;

import com.sitefilm.etl.domain.model.locale.DBIso;
import com.sitefilm.etl.domain.model.locale.Iso3166;
import com.sitefilm.etl.domain.model.locale.Iso639;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class LocaleRegistry {
    private static final Set<String> DB_LOCALES = Set.of(
            DBIso.ISO_RU.getCode(),
            DBIso.ISO_EN.getCode(),
            DBIso.ISO_FR.getCode(),
            DBIso.ISO_ES.getCode(),
            DBIso.ISO_DE.getCode(),
            DBIso.ISO_JP.getCode());

    private static final Set<String> DB_LOCALES_WITHOUT_US = Set.of(
            DBIso.ISO_RU.getCode(),
            DBIso.ISO_FR.getCode(),
            DBIso.ISO_ES.getCode(),
            DBIso.ISO_DE.getCode(),
            DBIso.ISO_JP.getCode());

    private static final Set<String> ISO_639_1 = Set.of(
            Iso639.ISO_639_1_RU.getCode(),
            Iso639.ISO_639_1_FR.getCode(),
            Iso639.ISO_639_1_DE.getCode(),
            Iso639.ISO_639_1_ES.getCode(),
            Iso639.ISO_639_1_EN.getCode(),
            Iso639.ISO_639_1_JP.getCode());

    private static final Set<String> ISO_639_1_WITHOUT_US = Set.of(
            Iso639.ISO_639_1_RU.getCode(),
            Iso639.ISO_639_1_FR.getCode(),
            Iso639.ISO_639_1_DE.getCode(),
            Iso639.ISO_639_1_ES.getCode(),
            Iso639.ISO_639_1_JP.getCode());

    private static final Set<String> ISO_3166_1 = Set.of(
            Iso3166.ISO_3166_1_RU.getCode(),
            Iso3166.ISO_3166_1_FR.getCode(),
            Iso3166.ISO_3166_1_DE.getCode(),
            Iso3166.ISO_3166_1_ES.getCode(),
            Iso3166.ISO_3166_1_EN.getCode(),
            Iso3166.ISO_3166_1_JP.getCode()
    );

    private static final Set<String> ISO_3166_1_WITHOUT_US = Set.of(
            Iso3166.ISO_3166_1_RU.getCode(),
            Iso3166.ISO_3166_1_FR.getCode(),
            Iso3166.ISO_3166_1_DE.getCode(),
            Iso3166.ISO_3166_1_ES.getCode(),
            Iso3166.ISO_3166_1_JP.getCode()
    );

    private static final List<String> SORTED_LOCALES = List.of(
            DBIso.ISO_EN.getCode(),
            DBIso.ISO_RU.getCode(),
            DBIso.ISO_FR.getCode(),
            DBIso.ISO_ES.getCode(),
            DBIso.ISO_DE.getCode(),
            DBIso.ISO_JP.getCode()
    );

    private static final Map<String, String> ISO_3166_1_TO_DB = Map.of(
            Iso3166.ISO_3166_1_RU.getCode(), DBIso.ISO_RU.getCode(),
            Iso3166.ISO_3166_1_FR.getCode(), DBIso.ISO_FR.getCode(),
            Iso3166.ISO_3166_1_DE.getCode(), DBIso.ISO_DE.getCode(),
            Iso3166.ISO_3166_1_ES.getCode(), DBIso.ISO_ES.getCode(),
            Iso3166.ISO_3166_1_EN.getCode(), DBIso.ISO_EN.getCode(),
            Iso3166.ISO_3166_1_JP.getCode(), DBIso.ISO_JP.getCode()
    );

    private static final Map<String, String> ISO_639_1_TO_DB = Map.of(
             Iso639.ISO_639_1_RU.getCode(), DBIso.ISO_RU.getCode(),
             Iso639.ISO_639_1_FR.getCode(), DBIso.ISO_FR.getCode(),
             Iso639.ISO_639_1_DE.getCode(), DBIso.ISO_DE.getCode(),
             Iso639.ISO_639_1_ES.getCode(), DBIso.ISO_ES.getCode(),
             Iso639.ISO_639_1_EN.getCode(), DBIso.ISO_EN.getCode(),
             Iso639.ISO_639_1_JP.getCode(), DBIso.ISO_JP.getCode()
    );

    private static final Map<String, String> DB_TO_ISO_639_1 = Map.of(
             DBIso.ISO_RU.getCode(),Iso639.ISO_639_1_RU.getCode(),
             DBIso.ISO_FR.getCode(),Iso639.ISO_639_1_FR.getCode(),
             DBIso.ISO_DE.getCode(),Iso639.ISO_639_1_DE.getCode(),
             DBIso.ISO_ES.getCode(),Iso639.ISO_639_1_ES.getCode(),
             DBIso.ISO_EN.getCode(),Iso639.ISO_639_1_EN.getCode(),
             DBIso.ISO_JP.getCode(), Iso639.ISO_639_1_JP.getCode()
    );

    public String locale639ToDB(String code) {
        String locale = ISO_639_1_TO_DB.get(code);
        if (locale == null) {
            throw new IllegalArgumentException("Unknown ISO 639 code: " + code);
        }
        return locale;
    }

    public String locale3166ToDB(String code) {
        String locale = ISO_3166_1_TO_DB.get(code);
        if (locale == null) {
            throw new IllegalArgumentException("Unknown ISO 3166 code: " + code);
        }
        return locale;
    }

    public String dbLocaleTo639(String locale) {
        String code = DB_TO_ISO_639_1.get(locale);
        if (code == null) {
            throw new IllegalArgumentException("Unknown locale: " + locale);
        }
        return code;
    }

    public static List<String> getSortedLocales() {return SORTED_LOCALES;}

    public static Set<String> getDBLocales() {
        return DB_LOCALES;
    }

    public static Set<String> getDbLocalesWithoutUs() {
        return DB_LOCALES_WITHOUT_US;
    }

    public static Set<String> getIso6391() {
        return ISO_639_1;
    }

    public static Set<String> getIso6391WithoutUs() {
        return ISO_639_1_WITHOUT_US;
    }

    public static Set<String> getIso31661() {
        return ISO_3166_1;
    }

    public static Set<String> getIso31661WithoutUs() {
        return ISO_3166_1_WITHOUT_US;
    }
}