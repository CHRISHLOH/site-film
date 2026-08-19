package com.sitefilm.etl.infrastructure.provider.anilist.validator;

import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Characters;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Date;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Media;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Staff;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Studios;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Tag;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Title;
import com.sitefilm.etl.infrastructure.provider.anilist.client.response.Trailer;

import java.util.List;

public record ValidatedMedia(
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
        String coverImageUrl,
        String bannerImage,
        Trailer trailer,
        List<Tag> tags,
        Studios studios,
        Characters characters,
        Staff staff
) {
}
