package com.sitefilm.etl.infrastructure.persistense.tmdb.service;

import com.sitefilm.etl.domain.model.content.Content;
import com.sitefilm.etl.domain.model.content.PersistedContent;
import com.sitefilm.etl.infrastructure.persistense.ContentDetailsPersistenceFactory;
import com.sitefilm.etl.infrastructure.persistense.tmdb.service.fallback.ContentFallbackService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContentPersistenceService {
    private final ContentDetailsPersistenceFactory contentFactory;
    private final ContentFallbackService fallbackService;

    public ContentPersistenceService(ContentDetailsPersistenceFactory contentFactory,
                                     ContentFallbackService fallbackService) {
        this.contentFactory = contentFactory;
        this.fallbackService = fallbackService;
    }

    @Transactional
    public PersistedContent save(Content content) {
        Long contentId = fallbackService.saveContentSafely(content);
        ContentDetailsPersistenceService service = contentFactory.getFor(content.getContentType());
        short contentStatusId = content.getStatus() != null ? content.getStatus().getId() : 0;
        var episodeExternalToDbId = service.saveDetails(content.getDetails(), contentId, content.getExternalId(), contentStatusId);
        fallbackService.saveTranslationsSafely(content.getTranslations(), contentId, content.getExternalId());
        return new PersistedContent(contentId, episodeExternalToDbId);
    }
}