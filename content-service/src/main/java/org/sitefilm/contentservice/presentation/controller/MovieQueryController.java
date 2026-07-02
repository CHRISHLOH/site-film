package org.sitefilm.contentservice.presentation.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.dto.movie.ContentStatisticsDto;
import org.sitefilm.contentservice.application.dto.movie.MovieDetailsDto;
import org.sitefilm.contentservice.application.dto.movie.MoviePersonDto;
import org.sitefilm.contentservice.application.dto.movie.MovieSummaryDto;
import org.sitefilm.contentservice.application.service.MovieQueryService;
import org.sitefilm.contentservice.infrastructure.config.ContentLocaleResolver;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/movies")
@RequiredArgsConstructor
public class MovieQueryController {

    private final MovieQueryService movieQueryService;
    private final ContentLocaleResolver localeResolver;

    @GetMapping
    public Page<MovieSummaryDto> getMovies(
            HttpServletRequest request,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) Long genreId,
            @RequestParam(required = false) Long countryId) {
        return movieQueryService.getMovies(page, size, sort, genreId, countryId, localeResolver.resolve(request));
    }

    @GetMapping("/{id}")
    public MovieDetailsDto getMovieById(HttpServletRequest request, @PathVariable Long id) {
        return movieQueryService.getMovieById(id, localeResolver.resolve(request));
    }

    @GetMapping("/search")
    public Page<MovieSummaryDto> searchMovies(
            HttpServletRequest request,
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return movieQueryService.searchMovies(q, page, size, localeResolver.resolve(request));
    }

    @GetMapping("/{id}/persons")
    public List<MoviePersonDto> getMoviePersons(
            HttpServletRequest request,
            @PathVariable Long id,
            @RequestParam(required = false) Long careerId) {
        return movieQueryService.getMoviePersons(id, careerId, localeResolver.resolve(request));
    }

    @GetMapping("/{id}/statistics")
    public ContentStatisticsDto getMovieStatistics(@PathVariable Long id) {
        return movieQueryService.getMovieStatistics(id);
    }
}