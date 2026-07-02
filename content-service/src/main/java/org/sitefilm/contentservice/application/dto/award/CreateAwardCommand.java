package org.sitefilm.contentservice.application.dto.award;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Map;

public record CreateAwardCommand(
        @NotBlank String machineName,
        String logoUrl,
        Long countryId,
        Integer foundedYear,
        @NotNull Map<String, String> translations,
        @Valid List<CategoryInput> categories
) {
    public record CategoryInput(
            @NotBlank String machineName,
            @NotNull Map<String, String> translations
    ) {}
}