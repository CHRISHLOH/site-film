package com.sitefilm.etl.infrastructure.persistense.tmdb.service.fallback;

import com.sitefilm.etl.domain.model.content.Content;
import com.sitefilm.etl.domain.model.content.DataContentTranslation;
import com.sitefilm.etl.domain.port.repository.ContentRepositoryPort;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordFactory;
import com.sitefilm.etl.infrastructure.persistense.tmdb.fail.FailedRecordRecorder;
import com.sitefilm.etl.infrastructure.persistense.tmdb.service.BatchFallbackHelper;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ContentFallbackService {
    private final ContentRepositoryPort contentRepository;
    private final FailedRecordRecorder recorder;
    private final FailedRecordFactory failedRecordFactory;
    private final ContentTranslationFallbackService translationFallbackService;
    private final BatchFallbackHelper batchFallbackHelper;

    public ContentFallbackService(ContentRepositoryPort contentRepository,
                                  FailedRecordRecorder recorder,
                                  FailedRecordFactory failedRecordFactory,
                                  ContentTranslationFallbackService translationFallbackService,
                                  BatchFallbackHelper batchFallbackHelper) {
        this.contentRepository = contentRepository;
        this.recorder = recorder;
        this.failedRecordFactory = failedRecordFactory;
        this.translationFallbackService = translationFallbackService;
        this.batchFallbackHelper = batchFallbackHelper;
    }

    public Long saveContentSafely(Content content) {
        try {
            return contentRepository.saveContent(content);
        } catch (DataAccessException e) {
            recorder.record(() -> failedRecordFactory.getSaveContentFailedRecord(content, e));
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
