package org.sitefilm.contentservice.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.domain.dictionary.Career;
import org.sitefilm.contentservice.domain.dictionary.Country;
import org.sitefilm.contentservice.domain.dictionary.Genre;
import org.sitefilm.contentservice.domain.dictionary.Language;
import org.sitefilm.contentservice.domain.port.out.DictionaryMutationPort;
import org.sitefilm.contentservice.infrastructure.persistence.mapper.DictionaryWriteMapper;
import org.sitefilm.contentservice.infrastructure.persistence.repository.CareerJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.CountryJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.GenreJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.LanguageJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional
public class DictionaryPersistenceAdapter implements DictionaryMutationPort {

    private final GenreJpaRepository genreJpaRepository;
    private final CountryJpaRepository countryJpaRepository;
    private final CareerJpaRepository careerJpaRepository;
    private final LanguageJpaRepository languageJpaRepository;
    private final DictionaryWriteMapper mapper;

    @Override
    public Genre saveGenre(Genre genre) {
        return mapper.toDomain(genreJpaRepository.save(mapper.toGenreEntity(genre)));
    }

    @Override
    public Optional<Genre> findGenreById(Long id) {
        return genreJpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public void deleteGenreById(Long id) {
        genreJpaRepository.deleteById(id);
    }

    @Override
    public Country saveCountry(Country country) {
        return mapper.toDomain(countryJpaRepository.save(mapper.toCountryEntity(country)));
    }

    @Override
    public Optional<Country> findCountryById(Long id) {
        return countryJpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public void deleteCountryById(Long id) {
        countryJpaRepository.deleteById(id);
    }

    @Override
    public Career saveCareer(Career career) {
        return mapper.toDomain(careerJpaRepository.save(mapper.toCareerEntity(career)));
    }

    @Override
    public Optional<Career> findCareerById(Long id) {
        return careerJpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public void deleteCareerById(Long id) {
        careerJpaRepository.deleteById(id);
    }

    @Override
    public Language saveLanguage(Language language) {
        return mapper.toDomain(languageJpaRepository.save(mapper.toLanguageEntity(language)));
    }

    @Override
    public Optional<Language> findLanguageById(Long id) {
        return languageJpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public void deleteLanguageById(Long id) {
        languageJpaRepository.deleteById(id);
    }
}