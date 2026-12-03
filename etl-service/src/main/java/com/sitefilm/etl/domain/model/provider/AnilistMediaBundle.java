package com.sitefilm.etl.domain.model.provider;

import com.sitefilm.etl.domain.model.provider.anilist.ExternalLinkSourcesProvider;

import java.util.List;

public record AnilistMediaBundle(
        ProviderContent content,
        List<ProviderTag> tags,
        List<ProviderStudio> studios,
        List<ExternalLinkSourcesProvider> externalLink,
        List<ProviderCharacterEdge> characterEdges,
        List<ProviderStaffEdge> staffEdges,
        List<ProviderPerson> persons
) {}
