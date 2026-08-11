package com.sitefilm.etl.infrastructure.persistense.tmdb.service.fallback;

import com.sitefilm.etl.domain.model.content.MovieDetails;
import com.sitefilm.etl.domain.port.repository.MovieDetailsRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MovieDetailsFallbackService {

    private final MovieDetailsRepositoryPort movieRepository;

    public MovieDetailsFallbackService(MovieDetailsRepositoryPort movieRepository) {
        this.movieRepository = movieRepository;
    }

    @Transactional(propagation = Propagation.NESTED)
    public void persistMovieDetails(MovieDetails movieDetails, Long contentId) {
        movieRepository.saveDetails(movieDetails, contentId);
    }
}