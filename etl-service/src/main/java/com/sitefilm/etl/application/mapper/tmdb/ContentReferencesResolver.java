package com.sitefilm.etl.application.mapper.tmdb;

import com.sitefilm.etl.application.cache.DictionaryRegistry;
import com.sitefilm.etl.domain.model.content.Content;
import com.sitefilm.etl.domain.model.dictionaries.Country;
import com.sitefilm.etl.domain.model.dictionaries.Genre;
import com.sitefilm.etl.domain.model.dictionaries.Language;
import com.sitefilm.etl.domain.model.enums.DictionaryType;
import com.sitefilm.etl.domain.model.failed.EntityType;
import com.sitefilm.etl.domain.model.ref.ContentGenre;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordsRepository;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class ContentReferencesResolver {
    private final DictionaryRegistry cache;
    private final FailedRecordsRepository failedRecordsRepository;
    private final FailedRecordFactory failedRecordFactory;

    public ContentReferencesResolver(DictionaryRegistry cache,
                                     FailedRecordsRepository failedRecordsRepository,
                                     FailedRecordFactory failedRecordFactory) {
        this.cache = cache;
        this.failedRecordsRepository = failedRecordsRepository;
        this.failedRecordFactory = failedRecordFactory;
    }

    public Content resolveReferences(Content content,
                                     List<Genre> genreExternalIds,
                                     Set<Country> countryIsoCodes,
                                     Set<Language> languageIsoCodes,
                                     String originalLanguageIso) {
        content.setGenres(genresRefMapping(content.getExternalId(), genreExternalIds));
        content.setCountries(countriesRefMapping(content.getExternalId(), countryIsoCodes));
        content.setSpokenLanguages(spokenLanguagesRefMapping(content.getExternalId(), languageIsoCodes));
        content.setOriginalLanguageId(originalLanguageRefMapping(content.getExternalId(), originalLanguageIso));
        return content;
    }

    private Short originalLanguageRefMapping(Long contentExternalId, String originalLanguageIso) {
        if (originalLanguageIso == null || originalLanguageIso.isBlank()) {
            return null;
        }
        Language canonical = cache.getLanguage(new Language(null, originalLanguageIso, java.util.Map.of()));
        if (canonical == null) {
            saveUnknownKey(EntityType.CONTENT, contentExternalId, DictionaryType.LANGUAGE, originalLanguageIso);
            return null;
        }
        return canonical.getId();
    }

    private Set<ContentGenre> genresRefMapping(Long contentExternalId, List<Genre> genres) {
        Set<ContentGenre> result = new HashSet<>(genres.size());
        short order = 1;
        for (Genre genre : genres) {
            List<Genre> canonical = cache.getGenre(genre);
            if (canonical.isEmpty()) {
                saveUnknownKey(EntityType.CONTENT, contentExternalId, DictionaryType.GENRE,
                        String.valueOf(genre.getExternalId()));
                continue;
            }
            for (Genre mapped : canonical) {
                result.add(new ContentGenre(null, mapped.getId(), order++));
            }
        }
        return result;
    }

    private Set<Short> countriesRefMapping(Long contentExternalId, Set<Country> countries) {
        Set<Short> result = new HashSet<>(countries.size());
        for (Country country : countries) {
            Country canonical = cache.getCountry(country);
            if (canonical == null) {
                saveUnknownKey(EntityType.CONTENT, contentExternalId, DictionaryType.COUNTRY,
                        country.getIso_3166_1());
                continue;
            }
            result.add(canonical.getId());
        }
        return result;
    }

    private Set<Short> spokenLanguagesRefMapping(Long contentExternalId, Set<Language> languages) {
        Set<Short> result = new HashSet<>(languages.size());
        for (Language language : languages) {
            Language canonical = cache.getLanguage(language);
            if (canonical == null) {
                saveUnknownKey(EntityType.CONTENT, contentExternalId, DictionaryType.LANGUAGE,
                        language.getIso_639_1());
                continue;
            }
            result.add(canonical.getId());
        }
        return result;
    }

    private void saveUnknownKey(EntityType entityType, Long externalId, DictionaryType dictionaryType, String key) {
        failedRecordsRepository.saveFailedRecord(
                failedRecordFactory.getUnknownDictionaryKeyFailedRecord(entityType, externalId, dictionaryType, key)
        );
    }
}
