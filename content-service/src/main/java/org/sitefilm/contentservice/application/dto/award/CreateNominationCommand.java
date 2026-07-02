package org.sitefilm.contentservice.application.dto.award;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record CreateNominationCommand(
        @NotNull Long categoryId,
        @NotNull Long contentId,
        String workTitle,
        @NotNull Integer year,
        Integer editionNumber,
        Boolean isWinner,
        LocalDate ceremonyDate,
        String notes,
        @Valid List<TranslationInput> translations,
        @Valid List<PersonInput> persons
) {
    public record TranslationInput(
            @jakarta.validation.constraints.NotBlank String locale,
            String workTitle,
            String notes
    ) {}

    public record PersonInput(
            @NotNull Long personId,
            Long careerId,
            Integer displayOrder
    ) {}
}