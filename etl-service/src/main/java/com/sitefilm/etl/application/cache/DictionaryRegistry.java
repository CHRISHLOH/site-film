package com.sitefilm.etl.application.cache;

import com.sitefilm.etl.domain.model.dictionaries.DictionariesData;
import com.sitefilm.etl.domain.model.dictionaries.*;
import com.sitefilm.etl.domain.model.locale.DBIso;
import com.sitefilm.etl.infrastructure.persistense.tmdb.repository.CareerRepositoryAdapter;
import com.sitefilm.etl.infrastructure.persistense.tmdb.repository.CountryRepositoryAdapter;
import com.sitefilm.etl.infrastructure.persistense.tmdb.repository.GenreRepositoryAdapter;
import com.sitefilm.etl.infrastructure.persistense.tmdb.repository.LanguageRepositoryAdapter;
import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Component
public class DictionaryRegistry {
    private final GenreRepositoryAdapter genreRepository;
    private final CareerRepositoryAdapter careerRepository;
    private final CountryRepositoryAdapter countryRepository;
    private final LanguageRepositoryAdapter languageRepository;

    private Map<Integer, Genre> genreMap = new ConcurrentHashMap<>();
    private Map<String, Country> countryMap = new ConcurrentHashMap<>();
    private Map<CareerKey, Career> careerMap = new ConcurrentHashMap<>();
    private Map<String, Language> languageMap = new ConcurrentHashMap<>();

    public DictionaryRegistry(GenreRepositoryAdapter genreRepository,
                              CareerRepositoryAdapter careerRepository,
                              CountryRepositoryAdapter countryRepository,
                              LanguageRepositoryAdapter languageRepository) {
        this.genreRepository = genreRepository;
        this.careerRepository = careerRepository;
        this.countryRepository = countryRepository;
        this.languageRepository = languageRepository;
    }

    public void register(DictionariesData dictionariesData) {
        this.genreMap = dictionariesData.genres().stream()
                .collect(Collectors.toMap(Genre::getExternalId, g -> g));
        this.countryMap = dictionariesData.countries().stream()
                .collect(Collectors.toMap(Country::getIso_3166_1, c -> c));
        this.careerMap = dictionariesData.careers().stream()
                .collect(Collectors.toMap(
                        c -> new CareerKey(c.getType(), c.getTranslations().get(DBIso.ISO_EN.getCode())),
                        c -> c
                ));
        this.languageMap = dictionariesData.languages().stream()
                .collect(Collectors.toMap(Language::getIso_639_1, l -> l));
    }

    public Genre getGenre(Genre genre) {
        return genreMap.computeIfAbsent(
                genre.getExternalId(),
                key -> genreRepository.save(genre)
        );
    }

    public Country getCountry(Country country) {
        return countryMap.computeIfAbsent(
                country.getIso_3166_1(),
                key -> countryRepository.save(country)
        );
    }

    public Career getCareer(Career career) {
        CareerKey key = new CareerKey(career.getType(), career.getTranslations().get(DBIso.ISO_EN.getCode()));
        return careerMap.computeIfAbsent(
                key,
                k -> careerRepository.save(career)
        );
    }

    public Language getLanguage(Language language) {
        return languageMap.computeIfAbsent(
                language.getIso_639_1(),
                key -> languageRepository.save(language)
        );
    }
}
