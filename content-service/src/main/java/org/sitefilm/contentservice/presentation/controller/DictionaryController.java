package org.sitefilm.contentservice.presentation.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.dto.dictionary.CareerDto;
import org.sitefilm.contentservice.application.dto.dictionary.CountryDto;
import org.sitefilm.contentservice.application.dto.dictionary.GenreDto;
import org.sitefilm.contentservice.application.dto.dictionary.LanguageDto;
import org.sitefilm.contentservice.application.service.DictionaryService;
import org.sitefilm.contentservice.infrastructure.config.ContentLocaleResolver;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class DictionaryController {

    private final DictionaryService dictionaryService;
    private final ContentLocaleResolver localeResolver;

    @GetMapping("/genres")
    public List<GenreDto> getAllGenres(HttpServletRequest request) {
        return dictionaryService.getAllGenres(localeResolver.resolve(request));
    }

    @GetMapping("/genres/{id}")
    public GenreDto getGenreById(HttpServletRequest request, @PathVariable Long id) {
        return dictionaryService.getGenreById(id, localeResolver.resolve(request));
    }

    @GetMapping("/countries")
    public List<CountryDto> getAllCountries(HttpServletRequest request) {
        return dictionaryService.getAllCountries(localeResolver.resolve(request));
    }

    @GetMapping("/careers")
    public List<CareerDto> getAllCareers(HttpServletRequest request) {
        return dictionaryService.getAllCareers(localeResolver.resolve(request));
    }

    @GetMapping("/languages")
    public List<LanguageDto> getAllLanguages(HttpServletRequest request) {
        return dictionaryService.getAllLanguages(localeResolver.resolve(request));
    }
}