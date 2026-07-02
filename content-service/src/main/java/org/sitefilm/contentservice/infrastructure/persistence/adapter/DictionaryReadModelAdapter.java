package org.sitefilm.contentservice.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.dto.dictionary.CareerDto;
import org.sitefilm.contentservice.application.dto.dictionary.CountryDto;
import org.sitefilm.contentservice.application.dto.dictionary.GenreDto;
import org.sitefilm.contentservice.application.dto.dictionary.LanguageDto;
import org.sitefilm.contentservice.application.port.out.LoadDictionaryReadModelPort;
import org.sitefilm.contentservice.infrastructure.persistence.mapper.DictionaryReadMapper;
import org.sitefilm.contentservice.infrastructure.persistence.repository.CareerJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.CountryJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.GenreJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.LanguageJpaRepository;
import org.sitefilm.contentservice.presentation.advice.EntityNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DictionaryReadModelAdapter implements LoadDictionaryReadModelPort {

    private final GenreJpaRepository genreJpaRepository;
    private final CountryJpaRepository countryJpaRepository;
    private final CareerJpaRepository careerJpaRepository;
    private final LanguageJpaRepository languageJpaRepository;
    private final DictionaryReadMapper dictionaryReadMapper;

    @Override
    public List<GenreDto> findAllGenres(String locale) {
        return dictionaryReadMapper.toGenreDtoList(genreJpaRepository.findAll(), locale);
    }

    @Override
    public GenreDto findGenreById(Long id, String locale) {
        return genreJpaRepository.findById(id)
                .map(g -> dictionaryReadMapper.toGenreDto(g, locale))
                .orElseThrow(() -> new EntityNotFoundException("Genre", id));
    }

    @Override
    public List<CountryDto> findAllCountries(String locale) {
        return dictionaryReadMapper.toCountryDtoList(countryJpaRepository.findAll(), locale);
    }

    @Override
    public List<CareerDto> findAllCareers(String locale) {
        return dictionaryReadMapper.toCareerDtoList(careerJpaRepository.findAll(), locale);
    }

    @Override
    public List<LanguageDto> findAllLanguages(String locale) {
        return dictionaryReadMapper.toLanguageDtoList(languageJpaRepository.findAll(), locale);
    }
}