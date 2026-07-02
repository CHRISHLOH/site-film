package org.sitefilm.contentservice.application.dto.movie;

public record MoviePersonDto(
        Long personId,
        String name,
        String originalName,
        String characterName,
        String careerName,
        String photoUrl
) {}
