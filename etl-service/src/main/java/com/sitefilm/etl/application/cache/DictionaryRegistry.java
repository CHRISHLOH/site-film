package com.sitefilm.etl.application.cache;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.dictionaries.DictionariesData;
import com.sitefilm.etl.domain.model.dictionaries.*;
import com.sitefilm.etl.domain.model.locale.DBIso;
import com.sitefilm.etl.infrastructure.persistense.tmdb.repository.CareerRepositoryAdapter;
import com.sitefilm.etl.infrastructure.persistense.tmdb.repository.CountryRepositoryAdapter;
import com.sitefilm.etl.infrastructure.persistense.tmdb.repository.GenreRepositoryAdapter;
import com.sitefilm.etl.infrastructure.persistense.tmdb.repository.LanguageRepositoryAdapter;
import org.springframework.stereotype.Component;

@Component
public class DictionaryRegistry {

    private final GenreRepositoryAdapter genreRepository;
    private final CareerRepositoryAdapter careerRepository;
    private final CountryRepositoryAdapter countryRepository;
    private final LanguageRepositoryAdapter languageRepository;

    private final Cache<Integer, Genre> genres = Caffeine.newBuilder().build();
    private final Cache<String, Genre> genresByName = Caffeine.newBuilder().build();
    private final Cache<String, Country> countries = Caffeine.newBuilder().build();
    private final Cache<CareerKey, Career> careers = Caffeine.newBuilder().build();
    private final Cache<String, Language> languages = Caffeine.newBuilder().build();

    public DictionaryRegistry(GenreRepositoryAdapter genreRepository,
                              CareerRepositoryAdapter careerRepository,
                              CountryRepositoryAdapter countryRepository,
                              LanguageRepositoryAdapter languageRepository) {
        this.genreRepository = genreRepository;
        this.careerRepository = careerRepository;
        this.countryRepository = countryRepository;
        this.languageRepository = languageRepository;
    }

    public void register(DictionariesData data) {
        data.genres().forEach(g -> genres.put(g.getExternalId(), g));
        data.countries().forEach(c -> countries.put(c.getIso_3166_1(), c));
        data.careers().forEach(c -> careers.put(careerKey(c), c));
        data.languages().forEach(l -> languages.put(l.getIso_639_1(), l));
    }

    public Genre getGenre(Genre genre) {
        return genres.get(genre.getExternalId(), _ -> genreRepository.save(genre));
    }

    /**
     * Name-based lookup для жанров без external_id (AniList).
     * Null-safe альтернатива getGenre: Caffeine не принимает null-ключи.
     */
    public Genre getGenreByName(String name, Source source) {
        return genresByName.get(source.getId() + ":" + name,
                _ -> genreRepository.saveByName(name, source));
    }

    public Country getCountry(Country country) {
        return countries.get(country.getIso_3166_1(), _ -> countryRepository.save(country));
    }

    public Career getCareer(Career career) {
        return careers.get(careerKey(career), _ -> careerRepository.save(career));
    }

    public Language getLanguage(Language language) {
        return languages.get(language.getIso_639_1(), _ -> languageRepository.save(language));
    }

    private static CareerKey careerKey(Career career) {
        return new CareerKey(career.getType(), career.getTranslations().get(DBIso.ISO_EN.getCode()));
    }
}
