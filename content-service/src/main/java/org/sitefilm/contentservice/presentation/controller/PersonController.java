package org.sitefilm.contentservice.presentation.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.dto.movie.MovieSummaryDto;
import org.sitefilm.contentservice.application.dto.person.PersonDetailsDto;
import org.sitefilm.contentservice.application.dto.person.PersonSummaryDto;
import org.sitefilm.contentservice.application.service.PersonQueryService;
import org.sitefilm.contentservice.infrastructure.config.ContentLocaleResolver;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/persons")
@RequiredArgsConstructor
public class PersonController {

    private final PersonQueryService personQueryService;
    private final ContentLocaleResolver localeResolver;

    @GetMapping
    public Page<PersonSummaryDto> getPersons(
            HttpServletRequest request,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search) {
        return personQueryService.getPersons(page, size, search, localeResolver.resolve(request));
    }

    @GetMapping("/{id}")
    public PersonDetailsDto getPersonById(HttpServletRequest request, @PathVariable Long id) {
        return personQueryService.getPersonById(id, localeResolver.resolve(request));
    }

    @GetMapping("/{id}/filmography")
    public Page<MovieSummaryDto> getFilmography(
            HttpServletRequest request,
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return personQueryService.getFilmography(id, localeResolver.resolve(request), page, size);
    }
}