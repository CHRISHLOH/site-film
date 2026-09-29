package com.sitefilm.etl.application.strategies.tmdb;

import com.sitefilm.etl.application.mapper.tmdb.ContentMapper;
import com.sitefilm.etl.application.mapper.tmdb.ContentReferencesResolver;
import com.sitefilm.etl.application.strategies.context.ContentLoadContext;
import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.content.Content;
import com.sitefilm.etl.domain.model.provider.ProviderContent;
import com.sitefilm.etl.infrastructure.provider.tmdb.adapter.TmdbContentAdapterFactory;
import org.springframework.stereotype.Component;

@Component
public class FetchContent implements LoadStep {
    private final ContentMapper contentMapper;
    private final TmdbContentAdapterFactory adapterFactory;
    private final ContentReferencesResolver resolver;

    public FetchContent(ContentMapper contentMapper, TmdbContentAdapterFactory adapterFactory, ContentReferencesResolver resolver) {
        this.contentMapper = contentMapper;
        this.adapterFactory = adapterFactory;
        this.resolver = resolver;
    }

    @Override
    public ContentLoadContext execute(ContentLoadContext context) {
        ProviderContent rawData = adapterFactory.provider(context.loadContentType()).fetchDetails(context.externalId());
        Content content = contentMapper.aggregateToDomain(rawData);
        content = resolver.resolveReferences(content, rawData.genreExternalIds(), rawData.countryIsoCodes(), rawData.languageIsoCodes(), Source.TMDB);
        return context.withFetchedContent(rawData.credits(), content);
    }
}