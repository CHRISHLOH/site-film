package com.sitefilm.etl.infrastructure.persistense.tmdb.service.fallback;

import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import com.sitefilm.etl.domain.port.repository.ContentRepositoryPort;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordsRepository;
import com.sitefilm.etl.infrastructure.persistense.tmdb.service.SavepointExecutor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ContentTranslationFallbackService {
    private final ContentRepositoryPort contentRepository;
    private final FailedRecordsRepository failureRecordsRepository;
    private final FailedRecordFactory failedRecordFactory;
    private final SavepointExecutor savepoint;

    public ContentTranslationFallbackService(ContentRepositoryPort contentRepository,
                                             FailedRecordsRepository failureRecordsRepository,
                                             FailedRecordFactory failedRecordFactory,
                                             SavepointExecutor savepoint) {
        this.contentRepository = contentRepository;
        this.failureRecordsRepository = failureRecordsRepository;
        this.failedRecordFactory = failedRecordFactory;
        this.savepoint = savepoint;
    }

    public void saveOneTranslationSafely(DataContentTranslation translation, Long contentId, Long externalId) {
        try {
            savepoint.run(() -> contentRepository.saveOneTranslation(translation, contentId));
        } catch (DataAccessException ex) {
            failureRecordsRepository.saveFailedRecord(
                    failedRecordFactory.getSaveTranslationFailedRecord(translation, externalId, ex)
            );
        }
    }
}
