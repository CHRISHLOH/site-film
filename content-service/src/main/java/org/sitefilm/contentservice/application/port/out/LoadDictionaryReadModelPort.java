package org.sitefilm.contentservice.application.port.out;

import org.sitefilm.contentservice.application.dto.dictionary.CareerDto;
import org.sitefilm.contentservice.application.dto.dictionary.CountryDto;
import org.sitefilm.contentservice.application.dto.dictionary.GenreDto;
import org.sitefilm.contentservice.application.dto.dictionary.LanguageDto;

import java.util.List;

public interface LoadDictionaryReadModelPort {

    List<GenreDto> findAllGenres(String locale);

    GenreDto findGenreById(Long id, String locale);

    List<CountryDto> findAllCountries(String locale);

    List<CareerDto> findAllCareers(String locale);

    List<LanguageDto> findAllLanguages(String locale);
}