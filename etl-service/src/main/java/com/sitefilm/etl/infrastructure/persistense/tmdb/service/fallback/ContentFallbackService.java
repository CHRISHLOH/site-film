package com.sitefilm.etl.infrastructure.persistense.tmdb.service.fallback;

import com.sitefilm.etl.domain.model.content.Content;
import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import com.sitefilm.etl.domain.port.repository.ContentRepositoryPort;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordsRepository;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ContentFallbackService {
    private final ContentRepositoryPort contentRepository;
    private final FailedRecordsRepository failureRecordsRepository;
    private final FailedRecordFactory failedRecordFactory;

    public ContentFallbackService(ContentRepositoryPort contentRepository, FailedRecordsRepository failureRecordsRepository, FailedRecordFactory failedRecordFactory) {
        this.contentRepository = contentRepository;
        this.failureRecordsRepository = failureRecordsRepository;
        this.failedRecordFactory = failedRecordFactory;
    }

    public Long saveContentSafely(Content content) {
        try {
            return contentRepository.saveContent(content);
        } catch (DataAccessException e) {
            failureRecordsRepository.saveFailedRecord(
                    failedRecordFactory.getSaveContentFailedRecord(content, e)
            );
            throw e;
        }
    }

    public void saveTranslationsSafely(List<DataContentTranslation> translations, Long contentId, Long externalId) {
        try {
            contentRepository.saveTranslations(translations, contentId);
        } catch (DataAccessException e) {
            for (DataContentTranslation translation : translations) {
                try {
                    contentRepository.saveOneTranslation(translation, contentId);
                } catch (DataIntegrityViolationException ex) {
                    DataContentTranslation dataContentTranslation = new DataContentTranslation(
                            translation.locale(),
                            null,
                            null,
                            null
                    );
                    contentRepository.saveOneTranslation(dataContentTranslation, contentId);
                    failureRecordsRepository.saveFailedRecord(
                            failedRecordFactory.getSaveTranslationFailedRecord(translation, externalId, ex)
                    );
                }
            }
        }
    }
}
