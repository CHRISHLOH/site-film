package com.sitefilm.etl.domain.port.repository;

import com.sitefilm.etl.domain.model.content.MovieDetails;

public interface MovieDetailsRepositoryPort {
    void saveDetails(MovieDetails details, Long contentId);
}