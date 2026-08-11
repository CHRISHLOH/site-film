package com.sitefilm.etl.infrastructure.persistense.tmdb.service.fallback;

import com.sitefilm.etl.domain.model.content.Content;
import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import com.sitefilm.etl.domain.port.repository.ContentRepositoryPort;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordsRepository;
import com.sitefilm.etl.infrastructure.persistense.tmdb.service.BatchFallbackHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class ContentFallbackService {
    private final ContentRepositoryPort contentRepository;
    private final FailedRecordsRepository failureRecordsRepository;
    private final FailedRecordFactory failedRecordFactory;
    private final ContentTranslationFallbackService translationFallbackService;
    private final BatchFallbackHelper batchFallbackHelper;

    public ContentFallbackService(ContentRepositoryPort contentRepository,
                                  FailedRecordsRepository failureRecordsRepository,
                                  FailedRecordFactory failedRecordFactory,
                                  ContentTranslationFallbackService translationFallbackService,
                                  BatchFallbackHelper batchFallbackHelper) {
        this.contentRepository = contentRepository;
        this.failureRecordsRepository = failureRecordsRepository;
        this.failedRecordFactory = failedRecordFactory;
        this.translationFallbackService = translationFallbackService;
        this.batchFallbackHelper = batchFallbackHelper;
    }

    @Transactional(propagation = Propagation.NESTED)
    public Long saveContentSafely(Content content) {
        try {
            return contentRepository.saveContent(content);
        } catch (DataAccessException e) {
            try {
                failureRecordsRepository.saveFailedRecord(
                        failedRecordFactory.getSaveContentFailedRecord(content, e)
                );
            } catch (RuntimeException ex) {
                log.error("Не удалось сохранить failed-record для контента externalId={}", content.getExternalId(), ex);
            }
            throw e;
        }
    }

    public void saveTranslationsSafely(List<DataContentTranslation> translations, Long contentId, Long externalId) {
        if (translations == null || translations.isEmpty()) return;
        batchFallbackHelper.saveBatchWithFallback(
                translations,
                ts -> contentRepository.saveTranslations(ts, contentId),
                t -> translationFallbackService.saveOneTranslationSafely(t, contentId, externalId)
        );
    }
}