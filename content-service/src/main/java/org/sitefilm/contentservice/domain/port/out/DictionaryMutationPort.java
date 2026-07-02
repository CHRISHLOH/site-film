package org.sitefilm.contentservice.domain.port.out;

import org.sitefilm.contentservice.domain.dictionary.Career;
import org.sitefilm.contentservice.domain.dictionary.Country;
import org.sitefilm.contentservice.domain.dictionary.Genre;
import org.sitefilm.contentservice.domain.dictionary.Language;

import java.util.Optional;

public interface DictionaryMutationPort {

    Genre saveGenre(Genre genre);

    Optional<Genre> findGenreById(Long id);

    void deleteGenreById(Long id);

    Country saveCountry(Country country);

    Optional<Country> findCountryById(Long id);

    void deleteCountryById(Long id);

    Career saveCareer(Career career);

    Optional<Career> findCareerById(Long id);

    void deleteCareerById(Long id);

    Language saveLanguage(Language language);

    Optional<Language> findLanguageById(Long id);

    void deleteLanguageById(Long id);
}