package com.sitefilm.etl.infrastructure.provider.tmdb.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SeriesTranslationsDto {
    @JsonProperty("iso_3166_1")
    private String iso3166;
    @JsonProperty("iso_639_1")
    private String iso639;
    @JsonProperty("name")
    private String name;
    @JsonProperty("english_name")
    private String englishName;
    @JsonProperty("data")
    private SeriesDataTranslations data;
}