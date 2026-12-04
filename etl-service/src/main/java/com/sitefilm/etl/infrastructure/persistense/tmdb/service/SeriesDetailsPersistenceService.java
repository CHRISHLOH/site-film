package com.sitefilm.etl.infrastructure.persistense.tmdb.service;

import com.sitefilm.etl.domain.model.content.SeriesDetails;
import com.sitefilm.etl.domain.model.content.enums.ContentType;
import com.sitefilm.etl.domain.model.failed.FailedRecord;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordRecorder;
import com.sitefilm.etl.infrastructure.persistense.tmdb.service.fallback.SeriesDetailsFallbackService;
import org.springframework.stereotype.Service;

@Service
public class SeriesDetailsPersistenceService extends AbstractDetailsPersistenceService<SeriesDetails> {
    private final SeriesDetailsFallbackService fallbackService;
    private final FailedRecordFactory failedRecordFactory;

    public SeriesDetailsPersistenceService(SeriesDetailsFallbackService fallbackService,
                                           FailedRecordRecorder recorder,
                                           FailedRecordFactory failedRecordFactory) {
        super(SeriesDetails.class, "сериала", recorder);
        this.fallbackService = fallbackService;
        this.failedRecordFactory = failedRecordFactory;
    }

    @Override
    public ContentType supports() {
        return ContentType.SERIES;
    }

    @Override
    protected void persist(SeriesDetails details, Long contentId) {
        fallbackService.persistSeriesDetails(details, contentId);
    }

    @Override
    protected FailedRecord buildFailedRecord(SeriesDetails details, Long externalId, RuntimeException e) {
        return failedRecordFactory.getSaveSeriesDetailsFailedRecord(details, externalId, e);
    }
}
