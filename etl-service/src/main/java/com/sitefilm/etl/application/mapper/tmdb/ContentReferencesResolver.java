package com.sitefilm.etl.application.mapper.tmdb;

import com.sitefilm.etl.application.cache.DictionaryRegistry;
import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.content.Content;
import com.sitefilm.etl.domain.model.dictionaries.Country;
import com.sitefilm.etl.domain.model.dictionaries.Genre;
import com.sitefilm.etl.domain.model.dictionaries.Language;
import com.sitefilm.etl.domain.model.locale.DBIso;
import com.sitefilm.etl.domain.model.ref.ContentGenre;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class ContentReferencesResolver {
    private final DictionaryRegistry cache;

    public ContentReferencesResolver(DictionaryRegistry cache) {
        this.cache = cache;
    }

    public Content resolveReferences(Content content,
                                     List<Genre> genreExternalIds,
                                     Set<Country> countryIsoCodes,
                                     Set<Language> languageIsoCodes,
                                     Source source) {
        Set<ContentGenre> contentGenres = genresRefMapping(genreExternalIds, source);
        Set<Short> contentCountries = countriesRefMapping(countryIsoCodes);
        Set<Short> contentLanguages = spokenLanguagesRefMapping(languageIsoCodes);
        content.setGenres(contentGenres);
        content.setCountries(contentCountries);
        content.setSpokenLanguages(contentLanguages);
        return content;
    }

    private Set<ContentGenre> genresRefMapping(List<Genre> genres, Source source) {
        Set<ContentGenre> result = new HashSet<>(genres.size());
        short order = 1;
        for (Genre genre : genres) {
            Short genreId = resolveGenreId(genre, source);
            if (genreId == null) {
                continue;
            }
            result.add(new ContentGenre(null, genreId, order++));
        }
        return result;
    }

    private Short resolveGenreId(Genre genre, Source source) {
        if (genre.getExternalId() != null) {
            return cache.getGenre(genre).getId();
        }
        String name = genre.getTranslations().get(DBIso.ISO_EN.getCode());
        if (name == null) {
            return null;
        }
        return cache.getGenreByName(name, source).getId();
    }

    private Set<Short> countriesRefMapping(Set<Country> countries) {
        return countries.stream().map(country ->
              cache.getCountry(country).getId()
            ).collect(Collectors.toSet());
    }

    private Set<Short> spokenLanguagesRefMapping(Set<Language> languages) {
        return languages.stream().map(language ->
            cache.getLanguage(language).getId()
        ).collect(Collectors.toSet());
    }
}
