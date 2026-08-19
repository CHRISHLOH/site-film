package com.sitefilm.etl.application.strategies;

import com.sitefilm.etl.application.strategies.context.AnilistLoadContext;

public interface AnilistLoadStep {
    AnilistLoadContext execute(AnilistLoadContext context);
}
