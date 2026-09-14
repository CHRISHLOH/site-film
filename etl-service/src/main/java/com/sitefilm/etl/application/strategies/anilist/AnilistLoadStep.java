package com.sitefilm.etl.application.strategies.anilist;

import com.sitefilm.etl.application.strategies.context.AnilistLoadContext;

public interface AnilistLoadStep {
    AnilistLoadContext execute(AnilistLoadContext context);
}
