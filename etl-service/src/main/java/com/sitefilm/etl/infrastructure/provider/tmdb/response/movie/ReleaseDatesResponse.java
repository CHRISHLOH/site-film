package com.sitefilm.etl.infrastructure.provider.tmdb.response.movie;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record ReleaseDatesResponse(
        @JsonProperty("results") List<CountryReleaseDates> results
) {
    public record CountryReleaseDates(
            @JsonProperty("iso_3166_1") String iso31661,
            @JsonProperty("release_dates") List<ReleaseDateEntry> releaseDates
    ) {
    }

    public record ReleaseDateEntry(
            @JsonProperty("certification") String certification
    ) {
    }
}
