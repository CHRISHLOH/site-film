package com.sitefilm.etl.application.usecase;

import com.sitefilm.etl.application.cache.DictionaryRegistry;
import com.sitefilm.etl.domain.model.dictionaries.DictionariesData;
import com.sitefilm.etl.domain.port.repository.CareerRepositoryPort;
import com.sitefilm.etl.domain.port.repository.CountryRepositoryPort;
import com.sitefilm.etl.domain.port.repository.GenreRepositoryPort;
import com.sitefilm.etl.domain.port.repository.LanguageRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicBoolean;

@Component
public class TmdbDictionariesLoadUseCase {
    private final GenreRepositoryPort genreRepository;
    private final LanguageRepositoryPort languageRepository;
    private final CareerRepositoryPort careerRepository;
    private final CountryRepositoryPort countryRepository;
    private final DictionaryRegistry cache;
    private final AtomicBoolean dictionariesLoaded = new AtomicBoolean(false);

    public TmdbDictionariesLoadUseCase(GenreRepositoryPort genreRepository,
                                       LanguageRepositoryPort languageRepository,
                                       CareerRepositoryPort careerRepository,
                                       CountryRepositoryPort countryRepository,
                                       DictionaryRegistry cache) {
        this.genreRepository = genreRepository;
        this.languageRepository = languageRepository;
        this.careerRepository = careerRepository;
        this.countryRepository = countryRepository;
        this.cache = cache;
    }

    public void loadDictionaries() {
        if (dictionariesLoaded.get()) {
            return;
        }
        DictionariesData data = new DictionariesData(
                genreRepository.findAllMapped(),
                careerRepository.findAllMapped(),
                countryRepository.findAllMapped(),
                languageRepository.findAllMapped()
        );
        if (!data.isComplete()) {
            throw new IllegalStateException(
                    "Канонические справочники или маппинги TMDB пусты — примените ченджлог content-service");
        }
        cache.register(data);
        dictionariesLoaded.set(true);
    }
}
