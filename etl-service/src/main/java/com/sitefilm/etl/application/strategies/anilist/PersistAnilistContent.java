package com.sitefilm.etl.application.strategies.anilist;

import com.sitefilm.etl.application.collector.MissingTranslationProcessor;
import com.sitefilm.etl.application.mapper.tmdb.ContentMapper;
import com.sitefilm.etl.application.mapper.tmdb.ContentReferencesResolver;
import com.sitefilm.etl.application.strategies.context.AnilistLoadContext;
import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.content.Content;
import com.sitefilm.etl.domain.model.provider.ProviderContent;
import com.sitefilm.etl.infrastructure.persistense.tmdb.service.ContentPersistenceService;
import org.springframework.stereotype.Component;

@Component
public class PersistAnilistContent implements AnilistLoadStep {

    private final ContentMapper contentMapper;
    private final ContentReferencesResolver resolver;
    private final ContentPersistenceService contentPersistenceService;
    private final MissingTranslationProcessor missingTranslationProcessor;

    public PersistAnilistContent(ContentMapper contentMapper,
                                 ContentReferencesResolver resolver,
                                 ContentPersistenceService contentPersistenceService,
                                 MissingTranslationProcessor missingTranslationProcessor) {
        this.contentMapper = contentMapper;
        this.resolver = resolver;
        this.contentPersistenceService = contentPersistenceService;
        this.missingTranslationProcessor = missingTranslationProcessor;
    }

    @Override
    public AnilistLoadContext execute(AnilistLoadContext context) {
        if (context.connectionsOnly() || context.bundle().content() == null) {
            return context;
        }
        ProviderContent raw = context.bundle().content();
        Content content = contentMapper.aggregateToDomain(raw);
        content = resolver.resolveReferences(content, raw.genreExternalIds(), raw.countryIsoCodes(), raw.languageIsoCodes(), Source.ANILIST);
        Long contentId = contentPersistenceService.save(content);
        missingTranslationProcessor.saveMissingContentTranslations(content.getTranslations(), contentId);
        return context.withContent(content).withSavedContentId(contentId);
    }
}
