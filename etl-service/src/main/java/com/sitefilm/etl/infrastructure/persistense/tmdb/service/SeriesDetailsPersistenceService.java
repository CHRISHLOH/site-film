package com.sitefilm.etl.infrastructure.persistense.tmdb.service;

import com.sitefilm.etl.domain.model.content.Details;
import com.sitefilm.etl.domain.model.content.SeriesDetails;
import com.sitefilm.etl.domain.model.content.enums.ContentType;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordsRepository;
import com.sitefilm.etl.infrastructure.persistense.tmdb.service.fallback.SeriesDetailsFallbackService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SeriesDetailsPersistenceService implements ContentDetailsPersistenceService {

    private final SeriesDetailsFallbackService fallbackService;
    private final FailedRecordsRepository failureRecordsRepository;
    private final FailedRecordFactory failedRecordFactory;

    public SeriesDetailsPersistenceService(SeriesDetailsFallbackService fallbackService,
                                           FailedRecordsRepository failureRecordsRepository,
                                           FailedRecordFactory failedRecordFactory) {
        this.fallbackService = fallbackService;
        this.failureRecordsRepository = failureRecordsRepository;
        this.failedRecordFactory = failedRecordFactory;
    }

    @Override
    public ContentType supports() {
        return ContentType.SERIES;
    }

    @Override
    public void saveDetails(Details details, Long contentId, Long externalId) {
        SeriesDetails seriesDetails = (SeriesDetails) details;
        try {
            fallbackService.persistSeriesDetails(seriesDetails, contentId);
        } catch (DataIntegrityViolationException e) {
            log.error("Ошибка сохранения деталей сериала контента {} (externalId={})", contentId, externalId, e);
            try {
                failureRecordsRepository.saveFailedRecord(
                        failedRecordFactory.getSaveSeriesDetailsFailedRecord(seriesDetails, externalId, e)
                );
            } catch (RuntimeException ex) {
                log.error("Не удалось сохранить failed-record для сериала externalId={}", externalId, ex);
            }
        } catch (DataAccessException e) {
            log.error("Неожиданная ошибка БД при сохранении деталей сериала контента {} (externalId={})", contentId, externalId, e);
            try {
                failureRecordsRepository.saveFailedRecord(
                        failedRecordFactory.getSaveSeriesDetailsFailedRecord(seriesDetails, externalId, e)
                );
            } catch (RuntimeException ex) {
                log.error("Не удалось сохранить failed-record для сериала externalId={}", externalId, ex);
            }
            throw e;
        }
    }
}