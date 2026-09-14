package com.sitefilm.etl.application.usecase;

import com.sitefilm.etl.application.strategies.tmdb.ContentLoadStrategy;
import com.sitefilm.etl.application.model.enums.LoadContentType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class LoadStrategyFactory {
    private final Map<LoadContentType, ContentLoadStrategy> strategies;

    public LoadStrategyFactory(List<ContentLoadStrategy> strategies) {
        this.strategies = strategies.stream().collect(Collectors.toMap(ContentLoadStrategy::supportedContentType, s -> s));
    }

    public ContentLoadStrategy getStrategy(LoadContentType contentType) {
        ContentLoadStrategy strategy = strategies.get(contentType);
        if (strategy == null) {
            throw new IllegalStateException("No ContentLoadStrategy registered for " + contentType);
        }
        return strategy;
    }
}
