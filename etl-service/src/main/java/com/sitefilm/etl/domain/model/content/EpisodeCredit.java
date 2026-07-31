package com.sitefilm.etl.domain.model.content;

public record EpisodeCredit(
        Long externalId,
        String character,
        Short order,
        String department,
        String job,
        boolean guest
) {
}