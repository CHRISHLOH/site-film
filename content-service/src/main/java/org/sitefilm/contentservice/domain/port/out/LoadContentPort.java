package org.sitefilm.contentservice.domain.port.out;

import org.sitefilm.contentservice.domain.content.Content;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface LoadContentPort {

    Optional<Content> findById(Long id);

    Page<Content> findMovies(Pageable pageable);

    Page<Content> findMoviesByGenreOrCountry(Long genreId, Long countryId, Pageable pageable);

    Page<Content> searchMovies(String query, Pageable pageable);
}