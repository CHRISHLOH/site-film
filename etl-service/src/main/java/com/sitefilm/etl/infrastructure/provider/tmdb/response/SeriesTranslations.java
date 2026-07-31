package com.sitefilm.etl.infrastructure.provider.tmdb.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class SeriesTranslations {
    @JsonProperty("translations")
    private List<SeriesTranslationsDto> seriesTranslations;
}