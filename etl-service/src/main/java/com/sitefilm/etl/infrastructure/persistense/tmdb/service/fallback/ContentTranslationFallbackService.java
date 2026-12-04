package com.sitefilm.etl.infrastructure.persistense.tmdb.service.fallback;

import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import com.sitefilm.etl.domain.port.repository.ContentRepositoryPort;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordRecorder;
import com.sitefilm.etl.infrastructure.persistense.tmdb.service.SavepointExecutor;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

@Service
public class ContentTranslationFallbackService {
    private final ContentRepositoryPort contentRepository;
    private final FailedRecordRecorder recorder;
    private final FailedRecordFactory failedRecordFactory;
    private final SavepointExecutor savepoint;

    public ContentTranslationFallbackService(ContentRepositoryPort contentRepository,
                                             FailedRecordRecorder recorder,
                                             FailedRecordFactory failedRecordFactory,
                                             SavepointExecutor savepoint) {
        this.contentRepository = contentRepository;
        this.recorder = recorder;
        this.failedRecordFactory = failedRecordFactory;
        this.savepoint = savepoint;
    }

    public void saveOneTranslationSafely(DataContentTranslation translation, Long contentId, Long externalId) {
        try {
            savepoint.run(() -> contentRepository.saveOneTranslation(translation, contentId));
        } catch (DataAccessException ex) {
            recorder.record(() -> failedRecordFactory.getSaveTranslationFailedRecord(translation, externalId, ex));
        }
    }
}
