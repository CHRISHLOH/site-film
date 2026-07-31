package com.sitefilm.etl.infrastructure.persistense.tmdb.service;

import com.sitefilm.etl.domain.model.content.Details;
import com.sitefilm.etl.domain.model.content.MovieDetails;
import com.sitefilm.etl.domain.model.content.enums.ContentType;
import com.sitefilm.etl.infrastructure.persistense.tmdb.DetailsRepositoryPort;
import com.sitefilm.etl.infrastructure.persistense.tmdb.MovieRepositoryAdapter;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordsRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class MovieDetailsPersistenceService implements ContentDetailsPersistenceService {
    private final DetailsRepositoryPort<MovieDetails> movieRepository;
    private final FailedRecordsRepository failureRecordsRepository;
    private final FailedRecordFactory failedRecordFactory;

    public MovieDetailsPersistenceService(MovieRepositoryAdapter movieRepository, FailedRecordsRepository failureRecordsRepository, FailedRecordFactory failedRecordFactory) {
        this.movieRepository = movieRepository;
        this.failureRecordsRepository = failureRecordsRepository;
        this.failedRecordFactory = failedRecordFactory;
    }

    @Override
    public ContentType supports() {
        return ContentType.MOVIE;
    }

    @Override
    public Map<Long, Long> saveDetails(Details details, Long contentId, Long externalId, short contentStatusId) {
        MovieDetails movieDetails = (MovieDetails) details;
        try {
            movieRepository.saveDetails(movieDetails, contentId);
        } catch (DataIntegrityViolationException e) {
            failureRecordsRepository.saveFailedRecord(
                    failedRecordFactory.getSaveDetailsFailedRecord(movieDetails, externalId, e)
            );
        }
        return Map.of();
    }
}