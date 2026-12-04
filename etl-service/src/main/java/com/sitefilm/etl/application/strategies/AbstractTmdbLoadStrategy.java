package com.sitefilm.etl.application.strategies;

import com.sitefilm.etl.application.strategies.context.ContentLoadContext;

import java.util.List;

public abstract class AbstractTmdbLoadStrategy implements ContentLoadStrategy {
    private final List<LoadStep> loadSteps;

    protected AbstractTmdbLoadStrategy(List<LoadStep> loadSteps) {
        this.loadSteps = loadSteps;
    }

    @Override
    public void loadContent(Long externalId) {
        ContentLoadContext context = ContentLoadContext.start(externalId, supportedContentType());
        for (LoadStep step : loadSteps) {
            context = step.execute(context);
        }
    }
}
