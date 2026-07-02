package org.sitefilm.contentservice.presentation.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;
import java.util.List;

public record CreatePersonRequest(
        @NotBlank String originalName,
        LocalDate birthDate,
        LocalDate deathDate,
        String gender,
        String birthPlace,
        Short knownAs,
        String photoUrl,
        Long externalId,
        String source,
        @Valid List<TranslationInput> translations
) {
    public record TranslationInput(
            @NotBlank String locale,
            String localeName,
            String biography
    ) {}
}