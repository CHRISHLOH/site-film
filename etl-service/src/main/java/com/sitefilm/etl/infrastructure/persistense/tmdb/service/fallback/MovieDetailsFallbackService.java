package com.sitefilm.etl.infrastructure.persistense.tmdb.service.fallback;

import com.sitefilm.etl.domain.model.content.MovieDetails;
import com.sitefilm.etl.infrastructure.persistense.tmdb.MovieRepositoryAdapter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MovieDetailsFallbackService {

    private final MovieRepositoryAdapter movieRepository;

    public MovieDetailsFallbackService(MovieRepositoryAdapter movieRepository) {
        this.movieRepository = movieRepository;
    }

    @Transactional(propagation = Propagation.NESTED)
    public void persistMovieDetails(MovieDetails movieDetails, Long contentId) {
        movieRepository.saveDetails(movieDetails, contentId);
    }
}