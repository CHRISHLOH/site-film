package com.sitefilm.etl.controller;

import com.sitefilm.etl.application.usecase.AnilistLoadUseCase;
import com.sitefilm.etl.application.usecase.TmdbLoadContentUseCase;
import com.sitefilm.etl.application.model.enums.LoadContentType;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@Validated
@RequestMapping("/etl")
public class StartEtlController {
    private final TmdbLoadContentUseCase tmdbLoadContentUseCase;
    private final AnilistLoadUseCase anilistLoadUseCase;

    @PostMapping("/movies")
    public String loadMovies() {
        tmdbLoadContentUseCase.loadAll(LoadContentType.TMDB_MOVIE);
        return "Отработало";
    }

    @PostMapping("/movie/{page}")
    public String loadMovie(@PathVariable("page") @Min(1) int page) {
        tmdbLoadContentUseCase.loadOne(LoadContentType.TMDB_MOVIE,  page);
        return "Отработало";
    }

    @PostMapping("/series")
    public String loadSeries() {
        tmdbLoadContentUseCase.loadAll(LoadContentType.TMDB_SERIES);
        return "Отработало";
    }

    @PostMapping("/series/{page}")
    public String loadSeries(@PathVariable("page") @Min(1) int page) {
        tmdbLoadContentUseCase.loadOne(LoadContentType.TMDB_SERIES,  page);
        return "Отработало";
    }

    @PostMapping("/anime")
    public String loadAnime() {
        anilistLoadUseCase.loadAll();
        return "Отработало";
    }

    @PostMapping("/anime/{page}")
    public String loadAnimePage(@PathVariable("page") @Min(1) int page) {
        anilistLoadUseCase.loadOne(page);
        return "Отработало";
    }
}
