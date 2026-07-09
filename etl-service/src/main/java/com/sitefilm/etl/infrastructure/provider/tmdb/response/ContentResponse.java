package com.sitefilm.etl.infrastructure.provider.tmdb.response;

import java.util.Set;

public interface ContentResponse {
    Long getExternalId();
    String getOriginalTitle();
    String getStatus();
    Set<GenreDto> getGenres();
    Set<RelationshipsCountryDto> getCountries();
    ContentTranslations getContentTranslations();
}
