package com.sitefilm.etl.infrastructure.persistense.tmdb.service;

import com.sitefilm.etl.domain.model.dictionaries.DictionariesData;
import com.sitefilm.etl.domain.port.repository.CareerRepositoryPort;
import com.sitefilm.etl.domain.port.repository.CountryRepositoryPort;
import com.sitefilm.etl.domain.port.repository.GenreRepositoryPort;
import com.sitefilm.etl.domain.port.repository.LanguageRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DictionaryPersistenceService {
    private final GenreRepositoryPort genreRepository;
    private final CountryRepositoryPort countryRepository;
    private final CareerRepositoryPort careerRepository;
    private final LanguageRepositoryPort languageRepository;

    public DictionaryPersistenceService(GenreRepositoryPort genreRepository, CountryRepositoryPort countryRepository, CareerRepositoryPort careerRepository, LanguageRepositoryPort languageRepository) {
        this.genreRepository = genreRepository;
        this.countryRepository = countryRepository;
        this.careerRepository = careerRepository;
        this.languageRepository = languageRepository;
    }

    @Transactional
    public void saveAll(DictionariesData data) {
        genreRepository.saveAll(data.genres());
        countryRepository.saveAll(data.countries());
        careerRepository.saveAll(data.careers());
        languageRepository.saveAll(data.languages());
    }
}
