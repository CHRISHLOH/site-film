package org.sitefilm.contentservice.application.port.out;

import org.sitefilm.contentservice.application.dto.movie.ContentStatisticsDto;
import org.sitefilm.contentservice.application.dto.movie.MovieDetailsDto;
import org.sitefilm.contentservice.application.dto.movie.MoviePersonDto;
import org.sitefilm.contentservice.application.dto.movie.MovieSummaryDto;
import org.springframework.data.domain.Page;

import java.util.List;

public interface LoadMovieReadModelPort {

    Page<MovieSummaryDto> findMovies(int page, int size, String sortBy,
                                      Long genreId, Long countryId, String locale);

    MovieDetailsDto findMovieDetails(Long id, String locale);

    Page<MovieSummaryDto> searchMovies(String query, int page, int size, String locale);

    List<MoviePersonDto> findMoviePersons(Long contentId, Long careerId, String locale);

    ContentStatisticsDto findMovieStatistics(Long contentId);
}