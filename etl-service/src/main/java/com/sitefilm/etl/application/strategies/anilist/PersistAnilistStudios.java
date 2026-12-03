package com.sitefilm.etl.application.strategies.anilist;

import com.sitefilm.etl.application.strategies.context.AnilistLoadContext;
import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.provider.ProviderStudio;
import com.sitefilm.etl.domain.model.studio.Studio;
import com.sitefilm.etl.infrastructure.persistense.anilist.StudioPersistenceService;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class PersistAnilistStudios implements AnilistLoadStep {

    private final StudioPersistenceService studioPersistenceService;

    public PersistAnilistStudios(StudioPersistenceService studioPersistenceService) {
        this.studioPersistenceService = studioPersistenceService;
    }

    @Override
    public AnilistLoadContext execute(AnilistLoadContext context) {
        List<ProviderStudio> providerStudios = context.studios();
        if (providerStudios == null || providerStudios.isEmpty()) {
            return context.withSavedStudios(context.savedStudios() != null
                    ? context.savedStudios() : Collections.emptySet());
        }
        List<Studio> studios = providerStudios.stream()
                .map(ps -> new Studio(null, ps.externalId(), ps.name(), Source.ANILIST, null, null))
                .toList();
        Set<Studio> saved = studioPersistenceService.save(studios);
        Set<Studio> all = new HashSet<>(context.savedStudios() != null
                ? context.savedStudios() : Collections.emptySet());
        all.addAll(saved);
        return context.withSavedStudios(all);
    }
}
