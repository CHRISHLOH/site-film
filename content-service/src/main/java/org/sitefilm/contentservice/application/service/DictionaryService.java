package org.sitefilm.contentservice.application.service;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.dto.dictionary.CareerDto;
import org.sitefilm.contentservice.application.dto.dictionary.CountryDto;
import org.sitefilm.contentservice.application.dto.dictionary.GenreDto;
import org.sitefilm.contentservice.application.dto.dictionary.LanguageDto;
import org.sitefilm.contentservice.application.port.out.LoadDictionaryReadModelPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DictionaryService {

    private final LoadDictionaryReadModelPort loadDictionaryReadModelPort;

    public List<GenreDto> getAllGenres(String locale) {
        return loadDictionaryReadModelPort.findAllGenres(locale);
    }

    public GenreDto getGenreById(Long id, String locale) {
        return loadDictionaryReadModelPort.findGenreById(id, locale);
    }

    public List<CountryDto> getAllCountries(String locale) {
        return loadDictionaryReadModelPort.findAllCountries(locale);
    }

    public List<CareerDto> getAllCareers(String locale) {
        return loadDictionaryReadModelPort.findAllCareers(locale);
    }

    public List<LanguageDto> getAllLanguages(String locale) {
        return loadDictionaryReadModelPort.findAllLanguages(locale);
    }
}