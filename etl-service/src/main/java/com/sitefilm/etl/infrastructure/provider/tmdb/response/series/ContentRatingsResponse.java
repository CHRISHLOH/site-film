package com.sitefilm.etl.infrastructure.provider.tmdb.response.series;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record ContentRatingsResponse(
        @JsonProperty("results") List<CountryRating> results
) {
    public record CountryRating(
            @JsonProperty("iso_3166_1") String iso31661,
            @JsonProperty("rating") String rating
    ) {
    }
}
