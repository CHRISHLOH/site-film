package org.sitefilm.contentservice.application.service;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.dto.movie.ContentStatisticsDto;
import org.sitefilm.contentservice.application.dto.movie.MovieDetailsDto;
import org.sitefilm.contentservice.application.dto.movie.MoviePersonDto;
import org.sitefilm.contentservice.application.dto.movie.MovieSummaryDto;
import org.sitefilm.contentservice.application.port.out.LoadMovieReadModelPort;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MovieQueryService {

    private final LoadMovieReadModelPort loadMovieReadModelPort;

    public Page<MovieSummaryDto> getMovies(int page, int size, String sort,
                                           Long genreId, Long countryId, String locale) {
        return loadMovieReadModelPort.findMovies(page, size, sort, genreId, countryId, locale);
    }

    public MovieDetailsDto getMovieById(Long id, String locale) {
        return loadMovieReadModelPort.findMovieDetails(id, locale);
    }

    public Page<MovieSummaryDto> searchMovies(String q, int page, int size, String locale) {
        return loadMovieReadModelPort.searchMovies(q, page, size, locale);
    }

    public List<MoviePersonDto> getMoviePersons(Long id, Long careerId, String locale) {
        return loadMovieReadModelPort.findMoviePersons(id, careerId, locale);
    }

    public ContentStatisticsDto getMovieStatistics(Long id) {
        return loadMovieReadModelPort.findMovieStatistics(id);
    }
}