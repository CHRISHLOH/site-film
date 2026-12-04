package com.sitefilm.etl.infrastructure.persistense.tmdb.service;

import com.sitefilm.etl.domain.model.content.Details;
import com.sitefilm.etl.domain.model.content.SeriesDetails;
import com.sitefilm.etl.domain.model.content.enums.ContentType;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordRecorder;
import com.sitefilm.etl.infrastructure.persistense.tmdb.service.fallback.SeriesDetailsFallbackService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SeriesDetailsPersistenceService implements ContentDetailsPersistenceService {

    private final SeriesDetailsFallbackService fallbackService;
    private final FailedRecordRecorder recorder;
    private final FailedRecordFactory failedRecordFactory;

    public SeriesDetailsPersistenceService(SeriesDetailsFallbackService fallbackService,
                                           FailedRecordRecorder recorder,
                                           FailedRecordFactory failedRecordFactory) {
        this.fallbackService = fallbackService;
        this.recorder = recorder;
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
            recorder.record(() -> failedRecordFactory.getSaveSeriesDetailsFailedRecord(seriesDetails, externalId, e));
        } catch (DataAccessException e) {
            log.error("Неожиданная ошибка БД при сохранении деталей сериала контента {} (externalId={})", contentId, externalId, e);
            recorder.record(() -> failedRecordFactory.getSaveSeriesDetailsFailedRecord(seriesDetails, externalId, e));
            throw e;
        }
    }
}
