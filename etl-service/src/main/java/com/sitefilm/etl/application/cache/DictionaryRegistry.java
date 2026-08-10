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
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

@Component
public class DictionaryRegistry {
    private final GenreRepositoryAdapter genreRepository;
    private final CareerRepositoryAdapter careerRepository;
    private final CountryRepositoryAdapter countryRepository;
    private final LanguageRepositoryAdapter languageRepository;

    private final AtomicReference<Snapshot> snapshot = new AtomicReference<>(Snapshot.EMPTY);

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
        snapshot.set(new Snapshot(
                dictionariesData.genres().stream()
                        .collect(Collectors.toConcurrentMap(Genre::getExternalId, g -> g)),
                dictionariesData.countries().stream()
                        .collect(Collectors.toConcurrentMap(Country::getIso_3166_1, c -> c)),
                dictionariesData.careers().stream()
                        .collect(Collectors.toConcurrentMap(
                                c -> new CareerKey(c.getType(), c.getTranslations().get(DBIso.ISO_EN.getCode())),
                                c -> c)),
                dictionariesData.languages().stream()
                        .collect(Collectors.toConcurrentMap(Language::getIso_639_1, l -> l))
        ));
    }

    public Genre getGenre(Genre genre) {
        return snapshot.get().genres().computeIfAbsent(
                genre.getExternalId(),
                key -> genreRepository.save(genre)
        );
    }

    public Country getCountry(Country country) {
        return snapshot.get().countries().computeIfAbsent(
                country.getIso_3166_1(),
                key -> countryRepository.save(country)
        );
    }

    public Career getCareer(Career career) {
        CareerKey key = new CareerKey(career.getType(), career.getTranslations().get(DBIso.ISO_EN.getCode()));
        return snapshot.get().careers().computeIfAbsent(
                key,
                k -> careerRepository.save(career)
        );
    }

    public Language getLanguage(Language language) {
        return snapshot.get().languages().computeIfAbsent(
                language.getIso_639_1(),
                key -> languageRepository.save(language)
        );
    }

    private record Snapshot(
            Map<Integer, Genre> genres,
            Map<String, Country> countries,
            Map<CareerKey, Career> careers,
            Map<String, Language> languages
    ) {
        static final Snapshot EMPTY = new Snapshot(
                new ConcurrentHashMap<>(),
                new ConcurrentHashMap<>(),
                new ConcurrentHashMap<>(),
                new ConcurrentHashMap<>()
        );
    }
}
