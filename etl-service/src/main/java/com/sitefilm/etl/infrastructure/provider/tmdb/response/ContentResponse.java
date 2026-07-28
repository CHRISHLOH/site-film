package com.sitefilm.etl.infrastructure.provider.tmdb.response;

import java.util.List;
import java.util.Set;

public interface ContentResponse {
    Long getExternalId();
    String getOriginalTitle();
    String getStatus();
    List<GenreDto> getGenres();
    Set<RelationshipsCountryDto> getCountries();
    ContentTranslations getContentTranslations();
}
