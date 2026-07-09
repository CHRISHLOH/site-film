package com.sitefilm.etl.application.mapper.tmdb;

import com.sitefilm.etl.domain.model.dictionaries.Career;
import com.sitefilm.etl.domain.model.dictionaries.Country;
import com.sitefilm.etl.domain.model.dictionaries.Genre;
import com.sitefilm.etl.domain.model.dictionaries.Language;
import com.sitefilm.etl.domain.model.locale.DBIso;
import com.sitefilm.etl.infrastructure.provider.tmdb.adapter.imported.CareerImported;
import com.sitefilm.etl.infrastructure.provider.tmdb.adapter.imported.CountryImported;
import com.sitefilm.etl.infrastructure.provider.tmdb.adapter.imported.GenreImported;
import com.sitefilm.etl.infrastructure.provider.tmdb.adapter.imported.LanguageImported;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class DictionaryMapper {

    public List<Genre> genreMapping(List<GenreImported> importedGenres) {
        Map<Integer, Genre> finalMap = new HashMap<>();
        for (GenreImported dto : importedGenres) {
            finalMap
                    .computeIfAbsent(dto.externalId(), extId -> new Genre(null, extId, new HashMap<>()))
                    .getTranslations()
                    .put(localeMapping(dto.language()), dto.name());
        }
        return new ArrayList<>(finalMap.values());
    }

    public List<Career> careerMapping(List<CareerImported> importedCareers) {
        return importedCareers.stream().map(dto ->
                new Career(null, dto.type(), dto.translations())
        ).toList();
    }

    public List<Country> countryMapping(List<CountryImported> importedCountries) {
        return importedCountries.stream().map(dto ->
                    new Country(null, dto.iso_3166_1(), dto.translations())
                ).toList();
    }

    public List<Language> languageMapping(List<LanguageImported> importedLanguages) {
        return importedLanguages.stream().map(dto -> {
            Map<String, String> translations = new HashMap<>();
            translations.put(DBIso.ISO_EN.getCode(), dto.english_name());
            return new Language(null, dto.iso_639_1(), translations);
        }).toList();
    }

    private String localeMapping(String language) {
        return switch (language) {
            case "en" -> "en-EN";
            case "es" -> "es-ES";
            case "fr" -> "fr-FR";
            case "de" -> "de-DE";
            case "ru" -> "ru-RU";
            default -> null;
        };
    }
}
