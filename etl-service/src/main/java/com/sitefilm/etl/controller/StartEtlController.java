package com.sitefilm.etl.controller;

import com.sitefilm.etl.application.usecase.TmdbLoadContentUseCase;
import com.sitefilm.etl.application.model.enums.LoadContentType;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@Validated
@RequestMapping("/etl")
public class StartEtlController {
    private final TmdbLoadContentUseCase tmdbLoadContentUseCase;
    private final EtlJobRunner jobRunner;

    @PostMapping("/movies")
    public ResponseEntity<String> loadMovies() {
        return jobRunner.startAsync("movies", () -> tmdbLoadContentUseCase.loadAll(LoadContentType.TMDB_MOVIE));
    }

    @PostMapping("/movie/{page}")
    public ResponseEntity<String> loadMovie(@PathVariable("page") @Min(1) int page) {
        return jobRunner.runSync("movie page " + page, () -> tmdbLoadContentUseCase.loadOne(LoadContentType.TMDB_MOVIE, page));
    }

    @PostMapping("/series")
    public ResponseEntity<String> loadSeries() {
        return jobRunner.startAsync("series", () -> tmdbLoadContentUseCase.loadAll(LoadContentType.TMDB_SERIES));
    }

    @PostMapping("/series/{page}")
    public ResponseEntity<String> loadSeries(@PathVariable("page") @Min(1) int page) {
        return jobRunner.runSync("series page " + page, () -> tmdbLoadContentUseCase.loadOne(LoadContentType.TMDB_SERIES, page));
    }
}
