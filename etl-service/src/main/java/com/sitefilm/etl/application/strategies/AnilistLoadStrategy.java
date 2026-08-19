package com.sitefilm.etl.application.strategies;

import com.sitefilm.etl.application.model.enums.LoadContentType;
import com.sitefilm.etl.application.strategies.context.AnilistLoadContext;
import com.sitefilm.etl.domain.model.provider.AnilistMediaBundle;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AnilistLoadStrategy {

    private final List<AnilistLoadStep> phase1Steps;
    private final List<AnilistLoadStep> connectionsSteps;

    public AnilistLoadStrategy(
            PersistAnilistContent persistContent,
            PersistAnilistPersons persistPersons,
            PersistAnilistCharacters persistCharacters,
            PersistAnilistStudios persistStudios,
            PersistAnilistTags persistTags,
            PersistAnilistRelationships persistRelationships
    ) {
        this.phase1Steps = List.of(
                persistContent,
                persistPersons,
                persistCharacters,
                persistStudios,
                persistTags,
                persistRelationships
        );
        this.connectionsSteps = List.of(
                persistPersons,
                persistCharacters,
                persistRelationships
        );
    }

    public AnilistLoadContext executePhase1(AnilistMediaBundle bundle) {
        AnilistLoadContext context = AnilistLoadContext.start(bundle, LoadContentType.ANILIST);
        for (AnilistLoadStep step : phase1Steps) {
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
        for (AnilistLoadStep step : connectionsSteps) {
            connectionsContext = step.execute(connectionsContext);
        }
        return connectionsContext;
    }
}
