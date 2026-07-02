package org.sitefilm.contentservice.application.dto.person;

import java.util.Set;

import org.sitefilm.contentservice.application.dto.dictionary.CareerDto;

public record PersonSummaryDto(
        Long id,
        String name,
        String originalName,
        String photoUrl,
        Set<CareerDto> careers
) {}
