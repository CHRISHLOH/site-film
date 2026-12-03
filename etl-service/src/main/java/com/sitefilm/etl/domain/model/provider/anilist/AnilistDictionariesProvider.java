package com.sitefilm.etl.domain.model.provider.anilist;

import java.util.List;

public record AnilistDictionariesProvider(
        GenreAnilistProvider genre,
        List<TagAnilistProvider> tag,
        List<ExternalLinkSourcesProvider> externalLink,
        List<MediaTypeProvider> mediaType,
        List<MediaFormatProvider> mediaFormat,
        List<MediaStatusProvider> mediaStatus,
        List<MediaSeasonProvider> mediaSeason,
        List<MediaSourcesProvider> mediaSources,
        List<MediaRelationsProvider> mediaRelations,
        List<CharacterRoles> characterRoles
) {}
