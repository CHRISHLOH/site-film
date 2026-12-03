package com.sitefilm.etl.application.strategies.tmdb;

import com.sitefilm.etl.application.strategies.context.ContentLoadContext;

public interface LoadStep {
    ContentLoadContext execute(ContentLoadContext context);
}
