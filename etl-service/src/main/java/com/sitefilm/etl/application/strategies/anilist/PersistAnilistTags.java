package com.sitefilm.etl.application.strategies.anilist;

import com.sitefilm.etl.application.strategies.context.AnilistLoadContext;
import com.sitefilm.etl.domain.model.Source;
import com.sitefilm.etl.domain.model.provider.ProviderTag;
import com.sitefilm.etl.domain.model.tag.Tag;
import com.sitefilm.etl.infrastructure.persistense.anilist.TagPersistenceService;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class PersistAnilistTags implements AnilistLoadStep {

    private final TagPersistenceService tagPersistenceService;

    public PersistAnilistTags(TagPersistenceService tagPersistenceService) {
        this.tagPersistenceService = tagPersistenceService;
    }

    @Override
    public AnilistLoadContext execute(AnilistLoadContext context) {
        List<ProviderTag> providerTags = context.tags();
        if (providerTags == null || providerTags.isEmpty()) {
            return context.withSavedTags(context.savedTags() != null
                    ? context.savedTags() : Collections.emptySet());
        }
        List<Tag> tags = providerTags.stream()
                .map(pt -> new Tag(null, pt.externalId(), pt.name(), Source.ANILIST, null, null))
                .toList();
        Set<Tag> saved = tagPersistenceService.save(tags);
        Set<Tag> all = new HashSet<>(context.savedTags() != null
                ? context.savedTags() : Collections.emptySet());
        all.addAll(saved);
        return context.withSavedTags(all);
    }
}
