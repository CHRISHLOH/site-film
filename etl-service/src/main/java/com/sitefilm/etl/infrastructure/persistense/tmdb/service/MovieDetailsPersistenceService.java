package com.sitefilm.etl.infrastructure.persistense.tmdb.service;

import com.sitefilm.etl.domain.model.content.Details;
import com.sitefilm.etl.domain.model.content.MovieDetails;
import com.sitefilm.etl.domain.model.content.enums.ContentType;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordsRepository;
import com.sitefilm.etl.infrastructure.persistense.tmdb.service.fallback.MovieDetailsFallbackService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class MovieDetailsPersistenceService implements ContentDetailsPersistenceService {
    private final MovieDetailsFallbackService fallbackService;
    private final FailedRecordsRepository failureRecordsRepository;
    private final FailedRecordFactory failedRecordFactory;

    public MovieDetailsPersistenceService(MovieDetailsFallbackService fallbackService, FailedRecordsRepository failureRecordsRepository, FailedRecordFactory failedRecordFactory) {
        this.fallbackService = fallbackService;
        this.failureRecordsRepository = failureRecordsRepository;
        this.failedRecordFactory = failedRecordFactory;
    }

    @Override
    public ContentType supports() {
        return ContentType.MOVIE;
    }

    @Override
    public void saveDetails(Details details, Long contentId, Long externalId) {
        MovieDetails movieDetails = (MovieDetails) details;
        try {
            fallbackService.persistMovieDetails(movieDetails, contentId);
        } catch (DataIntegrityViolationException e) {
            log.error("Ошибка сохранения деталей фильма контента {} (externalId={})", contentId, externalId, e);
            try {
                failureRecordsRepository.saveFailedRecord(
                        failedRecordFactory.getSaveDetailsFailedRecord(movieDetails, externalId, e)
                );
            } catch (RuntimeException ex) {
                log.error("Не удалось сохранить failed-record для фильма externalId={}", externalId, ex);
            }
        } catch (DataAccessException e) {
            log.error("Неожиданная ошибка БД при сохранении деталей фильма контента {} (externalId={})", contentId, externalId, e);
            try {
                failureRecordsRepository.saveFailedRecord(
                        failedRecordFactory.getSaveDetailsFailedRecord(movieDetails, externalId, e)
                );
            } catch (RuntimeException ex) {
                log.error("Не удалось сохранить failed-record для фильма externalId={}", externalId, ex);
            }
            throw e;
        }
    }
}