package com.sitefilm.etl.infrastructure.provider.anilist.client.response;

import java.util.List;

public record Media(
        Long id,
        Long idMal,
        Title title,
        String description,
        String format,
        String status,
        Integer episodes,
        Integer duration,
        Date startDate,
        Date endDate,
        String season,
        Integer seasonYear,
        String countryOfOrigin,
        String source,
        boolean isAdult,
        List<String> genres,
        List<String> synonyms,
        Integer averageScore,
        Integer popularity,
        String siteUrl,
        CoverImage coverImage,
        String bannerImage,
        Trailer trailer,
        List<Tag> tags,
        Studios studios,
        List<ExternalLink> externalLinks,
        Characters characters,
        Staff staff,
        Relations relations
) {
}