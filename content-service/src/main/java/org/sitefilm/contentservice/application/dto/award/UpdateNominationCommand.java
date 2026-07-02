package org.sitefilm.contentservice.application.dto.award;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record UpdateNominationCommand(
        @NotNull Long categoryId,
        @NotNull Long contentId,
        String workTitle,
        @NotNull Integer year,
        Integer editionNumber,
        Boolean isWinner,
        LocalDate ceremonyDate,
        String notes,
        @Valid List<CreateNominationCommand.TranslationInput> translations,
        @Valid List<CreateNominationCommand.PersonInput> persons
) {}