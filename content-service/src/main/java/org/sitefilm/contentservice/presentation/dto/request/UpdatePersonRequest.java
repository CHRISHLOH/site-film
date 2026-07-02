package org.sitefilm.contentservice.presentation.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;
import java.util.List;

public record UpdatePersonRequest(
        @NotBlank String originalName,
        LocalDate birthDate,
        LocalDate deathDate,
        String gender,
        String birthPlace,
        Short knownAs,
        String photoUrl,
        Long externalId,
        String source,
        @Valid List<CreatePersonRequest.TranslationInput> translations
) {}