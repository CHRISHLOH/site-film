package com.sitefilm.etl.infrastructure.persistense.tmdb.service;

import com.sitefilm.etl.domain.model.content.Details;
import com.sitefilm.etl.domain.model.failed.FailedRecord;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordRecorder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;

@Slf4j
public abstract class AbstractDetailsPersistenceService<D extends Details> implements ContentDetailsPersistenceService {
    private final Class<D> detailsType;
    private final String label;
    private final FailedRecordRecorder recorder;

    protected AbstractDetailsPersistenceService(Class<D> detailsType, String label, FailedRecordRecorder recorder) {
        this.detailsType = detailsType;
        this.label = label;
        this.recorder = recorder;
    }

    protected abstract void persist(D details, Long contentId);

    protected abstract FailedRecord buildFailedRecord(D details, Long externalId, RuntimeException e);

    @Override
    public void saveDetails(Details details, Long contentId, Long externalId) {
        D typed = detailsType.cast(details);
        try {
            persist(typed, contentId);
        } catch (DataIntegrityViolationException e) {
            log.error("Ошибка сохранения деталей {} контента {} (externalId={})", label, contentId, externalId, e);
            recorder.record(() -> buildFailedRecord(typed, externalId, e));
        } catch (DataAccessException e) {
            log.error("Неожиданная ошибка БД при сохранении деталей {} контента {} (externalId={})", label, contentId, externalId, e);
            recorder.record(() -> buildFailedRecord(typed, externalId, e));
            throw e;
        }
    }
}
