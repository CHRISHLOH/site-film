package com.sitefilm.etl.application.mapper.anilist;

import com.sitefilm.etl.domain.model.content.AnimeDetails;
import com.sitefilm.etl.domain.model.content.Content;
import com.sitefilm.etl.domain.model.ref.ContentTag;

import java.util.List;

/**
 * Результат маппинга AniList Media: контент, аниме-детали и теги контента.
 */
public record AnilistMappedContent(
        Content content,
        AnimeDetails animeDetails,
        List<ContentTag> tags
) {
}
