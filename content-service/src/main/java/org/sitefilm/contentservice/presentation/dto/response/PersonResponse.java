package org.sitefilm.contentservice.presentation.dto.response;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public record PersonResponse(
        Long id,
        String originalName,
        String gender,
        LocalDate birthDate,
        LocalDate deathDate,
        String birthPlace,
        Short knownAs,
        String photoUrl,
        Long externalId,
        String source,
        Instant createdAt,
        Instant updatedAt,
        Set<Long> careerIds,
        List<TranslationView> translations
) {
    public record TranslationView(
            String locale,
            String localeName,
            String biography
    ) {}
}