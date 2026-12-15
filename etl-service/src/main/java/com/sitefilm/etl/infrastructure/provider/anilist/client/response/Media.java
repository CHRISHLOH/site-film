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
        CoverImage coverImage,
        List<Tag> tags,
        Characters characters,
        Staff staff,
        Relations relations
) {
}
