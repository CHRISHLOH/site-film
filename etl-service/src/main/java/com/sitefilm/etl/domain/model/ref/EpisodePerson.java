package com.sitefilm.etl.domain.model.ref;

public record EpisodePerson(
        Long episodeId,
        Long personId,
        Short jobId,
        String characterName,
        Short displayOrder,
        boolean guest
) {}