package com.sitefilm.etl.application.strategies.anilist;

import com.sitefilm.etl.application.model.enums.LoadContentType;
import com.sitefilm.etl.application.strategies.context.AnilistLoadContext;
import com.sitefilm.etl.domain.model.provider.AnilistMediaBundle;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AnilistLoadStrategy {

    private final List<AnilistLoadStep> loadPage;
    private final List<AnilistLoadStep> loadConnections;

    public AnilistLoadStrategy(
            PersistAnilistContent persistContent,
            PersistAnilistPersons persistPersons,
            PersistAnilistCharacters persistCharacters,
            PersistAnilistStudios persistStudios,
            PersistAnilistTags persistTags,
            PersistAnilistRelationships persistRelationships
    ) {
        this.loadPage = List.of(
                persistContent,
                persistPersons,
                persistCharacters,
                persistStudios,
                persistTags,
                persistRelationships
        );
        this.loadConnections = List.of(
                persistPersons,
                persistCharacters,
                persistRelationships
        );
    }

    public AnilistLoadContext loadPage(AnilistMediaBundle bundle) {
        AnilistLoadContext context = AnilistLoadContext.start(bundle, LoadContentType.ANILIST);
        for (AnilistLoadStep step : loadPage) {
            context = step.execute(context);
        }
        return context;
    }

    public AnilistLoadContext executeConnections(AnilistLoadContext context, AnilistMediaBundle bundle) {
        AnilistLoadContext connectionsContext = AnilistLoadContext.startConnections(
                bundle,
                context.savedPersons(),
                context.savedCharacters(),
                context.savedStudios(),
                context.savedTags(),
                context.savedContentId(),
                LoadContentType.ANILIST
        );
        for (AnilistLoadStep step : loadConnections) {
            connectionsContext = step.execute(connectionsContext);
        }
        return connectionsContext;
    }
}
