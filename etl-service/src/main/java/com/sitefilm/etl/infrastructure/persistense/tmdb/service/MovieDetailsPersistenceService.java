package com.sitefilm.etl.infrastructure.persistense.tmdb.service;

import com.sitefilm.etl.domain.model.content.MovieDetails;
import com.sitefilm.etl.domain.model.content.enums.ContentType;
import com.sitefilm.etl.domain.model.failed.FailedRecord;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordRecorder;
import com.sitefilm.etl.infrastructure.persistense.tmdb.service.fallback.MovieDetailsFallbackService;
import org.springframework.stereotype.Service;

@Service
public class MovieDetailsPersistenceService extends AbstractDetailsPersistenceService<MovieDetails> {
    private final MovieDetailsFallbackService fallbackService;
    private final FailedRecordFactory failedRecordFactory;

    public MovieDetailsPersistenceService(MovieDetailsFallbackService fallbackService, FailedRecordRecorder recorder, FailedRecordFactory failedRecordFactory) {
        super(MovieDetails.class, "фильма", recorder);
        this.fallbackService = fallbackService;
        this.failedRecordFactory = failedRecordFactory;
    }

    @Override
    public ContentType supports() {
        return ContentType.MOVIE;
    }

    @Override
    protected void persist(MovieDetails details, Long contentId) {
        fallbackService.persistMovieDetails(details, contentId);
    }

    @Override
    protected FailedRecord buildFailedRecord(MovieDetails details, Long externalId, RuntimeException e) {
        return failedRecordFactory.getSaveDetailsFailedRecord(details, externalId, e);
    }
}
