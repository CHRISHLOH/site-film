package org.sitefilm.contentservice.application.dto.person;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.sitefilm.contentservice.domain.enums.Gender;
import org.sitefilm.contentservice.domain.enums.Source;

import java.time.LocalDate;
import java.util.List;

public record CreatePersonCommand(
        @NotBlank String originalName,
        LocalDate birthDate,
        LocalDate deathDate,
        Gender gender,
        String birthPlace,
        Short knownAs,
        String photoUrl,
        Long externalId,
        Source source,
        @Valid List<PersonTranslationInput> translations
) {
    public record PersonTranslationInput(
            @NotBlank String locale,
            String localeName,
            String biography
    ) {}
}