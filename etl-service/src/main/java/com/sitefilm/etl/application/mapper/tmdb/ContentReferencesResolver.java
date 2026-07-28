package com.sitefilm.etl.application.mapper.tmdb;

import com.sitefilm.etl.application.cache.DictionaryRegistry;
import com.sitefilm.etl.domain.model.content.Content;
import com.sitefilm.etl.domain.model.dictionaries.Country;
import com.sitefilm.etl.domain.model.dictionaries.Genre;
import com.sitefilm.etl.domain.model.dictionaries.Language;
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
                                     Set<Language> languageIsoCodes) {
        Set<ContentGenre> contentGenres = genresRefMapping(genreExternalIds);
        Set<Short> contentCountries = countriesRefMapping(countryIsoCodes);
        Set<Short> contentLanguages = spokenLanguagesRefMapping(languageIsoCodes);
        content.setGenres(contentGenres);
        content.setCountries(contentCountries);
        content.setSpokenLanguages(contentLanguages);
        return content;
    }

    private Set<ContentGenre> genresRefMapping(List<Genre> genres) {
        Set<ContentGenre> result = new HashSet<>(genres.size());
        short order = 1;
        for (Genre genre : genres) {
            ContentGenre contentGenre = new ContentGenre(
                    null,
                    cache.getGenre(genre).getId(),
                    order++
            );
            result.add(contentGenre);
        }
        return result;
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
