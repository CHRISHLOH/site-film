package com.sitefilm.etl.infrastructure.persistense.tmdb.service.fallback;

import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import com.sitefilm.etl.domain.port.repository.ContentRepositoryPort;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordsRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class ContentTranslationFallbackService {
    private final ContentRepositoryPort contentRepository;
    private final FailedRecordsRepository failureRecordsRepository;
    private final FailedRecordFactory failedRecordFactory;

    public ContentTranslationFallbackService(ContentRepositoryPort contentRepository,
                                             FailedRecordsRepository failureRecordsRepository,
                                             FailedRecordFactory failedRecordFactory) {
        this.contentRepository = contentRepository;
        this.failureRecordsRepository = failureRecordsRepository;
        this.failedRecordFactory = failedRecordFactory;
    }

    @Transactional(propagation = Propagation.NESTED)
    public void saveOneTranslationSafely(DataContentTranslation translation, Long contentId, Long externalId) {
        try {
            contentRepository.saveOneTranslation(translation, contentId);
        } catch (DataIntegrityViolationException ex) {
            failureRecordsRepository.saveFailedRecord(
                    failedRecordFactory.getSaveTranslationFailedRecord(translation, externalId, ex)
            );
        }
    }
}