package com.sitefilm.etl.domain.model.provider;

import java.util.List;

public record AnilistMediaBundle(
        ProviderContent content,
        List<ProviderCharacterEdge> characterEdges,
        List<ProviderStaffEdge> staffEdges,
        List<ProviderPerson> persons,
        List<ProviderStudio> studios,
        List<ProviderTag> tags,
        ConnectionCursors cursors
) {
}
