package com.sitefilm.etl.application.mapper.tmdb;

import com.sitefilm.etl.domain.model.dictionaries.Career;
import com.sitefilm.etl.domain.model.dictionaries.Country;
import com.sitefilm.etl.domain.model.dictionaries.Genre;
import com.sitefilm.etl.domain.model.dictionaries.Language;
import com.sitefilm.etl.domain.model.locale.DBIso;
import com.sitefilm.etl.domain.model.provider.ProviderCareer;
import com.sitefilm.etl.domain.model.provider.ProviderCountry;
import com.sitefilm.etl.domain.model.provider.ProviderGenre;
import com.sitefilm.etl.domain.model.provider.ProviderLanguage;
import com.sitefilm.etl.domain.service.LocaleRegistry;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
public class DictionaryMapper {

    private final LocaleRegistry localeRegistry;

    public DictionaryMapper(LocaleRegistry localeRegistry) {
        this.localeRegistry = localeRegistry;
    }

    public List<Genre> genreMapping(List<ProviderGenre> importedGenres) {
        Map<Integer, Genre> finalMap = new HashMap<>();
        for (ProviderGenre dto : importedGenres) {
            finalMap
                    .computeIfAbsent(dto.externalId(), extId -> new Genre(null, extId, new HashMap<>()))
                    .getTranslations()
                    .put(localeRegistry.locale639ToDB(dto.language()), dto.name());
        }
        return new ArrayList<>(finalMap.values());
    }

    public List<Career> careerMapping(List<ProviderCareer> importedCareers) {
        return importedCareers.stream().map(dto -> {
            Objects.requireNonNull(dto.translations().get(DBIso.ISO_EN.getCode()),
                    "career must have en-US translation");
            return new Career(null, dto.type(), dto.translations());
        }).toList();
    }

    public List<Country> countryMapping(List<ProviderCountry> importedCountries) {
        return importedCountries.stream().map(dto ->
                    new Country(null, dto.iso3166(), dto.translations())
                ).toList();
    }

    public List<Language> languageMapping(List<ProviderLanguage> importedLanguages) {
        return importedLanguages.stream().map(dto -> {
            Map<String, String> translations = new HashMap<>();
            translations.put(DBIso.ISO_EN.getCode(), dto.englishName());
            return new Language(null, dto.iso639(), translations);
        }).toList();
    }
}