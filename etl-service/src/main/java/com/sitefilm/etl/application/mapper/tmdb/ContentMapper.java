package com.sitefilm.etl.application.mapper.tmdb;

import com.sitefilm.etl.domain.model.content.Content;
import com.sitefilm.etl.domain.model.provider.ProviderContent;
import org.springframework.stereotype.Component;

import java.util.Collections;

@Component
public class ContentMapper {
    public Content aggregateToDomain(ProviderContent data) {
        return Content.builder()
                .originalTitle(data.originalTitle())
                .contentType(data.contentType())
                .statusId(data.statusId())
                .ageRating(data.ageRating())
                .posterUrl(data.posterUrl())
                .externalId(data.externalId())
                .source(data.source())
                .translations(data.translations())
                .genres(Collections.emptySet())
                .countries(Collections.emptySet())
                .spokenLanguages(Collections.emptySet())
                .details(data.details())
                .build();
    }
}