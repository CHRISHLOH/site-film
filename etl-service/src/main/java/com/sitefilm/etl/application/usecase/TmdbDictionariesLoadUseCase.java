package com.sitefilm.etl.application.usecase;

import com.sitefilm.etl.application.cache.DictionaryRegistry;
import com.sitefilm.etl.application.mapper.tmdb.DictionaryMapper;
import com.sitefilm.etl.domain.port.api.DictionariesProviderPort;
import com.sitefilm.etl.domain.model.dictionaries.DictionariesData;
import com.sitefilm.etl.domain.port.repository.CareerRepositoryPort;
import com.sitefilm.etl.domain.port.repository.CountryRepositoryPort;
import com.sitefilm.etl.domain.port.repository.GenreRepositoryPort;
import com.sitefilm.etl.domain.port.repository.LanguageRepositoryPort;
import com.sitefilm.etl.infrastructure.persistense.tmdb.service.DictionaryPersistenceService;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicBoolean;

@Component
public class TmdbDictionariesLoadUseCase {
    private final DictionariesProviderPort adapter;
    private final GenreRepositoryPort genreRepository;
    private final LanguageRepositoryPort languageRepository;
    private final CareerRepositoryPort careerRepository;
    private final CountryRepositoryPort countryRepository;
    private final DictionaryPersistenceService service;
    private final DictionaryMapper mapper;
    private final DictionaryRegistry cache;
    private final AtomicBoolean dictionariesLoaded = new AtomicBoolean(false);

    public TmdbDictionariesLoadUseCase(DictionariesProviderPort adapter, GenreRepositoryPort genreRepository, LanguageRepositoryPort languageRepository, CareerRepositoryPort careerRepository, CountryRepositoryPort countryRepository, DictionaryPersistenceService service, DictionaryMapper mapper, DictionaryRegistry cache) {
        this.adapter = adapter;
        this.genreRepository = genreRepository;
        this.languageRepository = languageRepository;
        this.careerRepository = careerRepository;
        this.countryRepository = countryRepository;
        this.service = service;
        this.mapper = mapper;
        this.cache = cache;
    }


    public void loadDictionaries() {
        if (dictionariesLoaded.get()) {
            return;
        }
        DictionariesData existing = loadFromDb();
        if (existing.isComplete()) {
            cache.register(existing);
            dictionariesLoaded.set(true);
            return;
        }
        DictionariesData fetched = fetchFromTmdb();
        service.saveAll(fetched);
        cache.register(loadFromDb());
        dictionariesLoaded.set(true);
    }

    private DictionariesData loadFromDb() {
        return new DictionariesData(
                genreRepository.findAll(),
                careerRepository.findAll(),
                countryRepository.findAll(),
                languageRepository.findAll()
        );
    }

    private DictionariesData fetchFromTmdb() {
        return new DictionariesData(
                mapper.genreMapping(adapter.fetchGenres()),
                mapper.careerMapping(adapter.fetchCareers()),
                mapper.countryMapping(adapter.fetchCountries()),
                mapper.languageMapping(adapter.fetchLanguages())
        );
    }
}
