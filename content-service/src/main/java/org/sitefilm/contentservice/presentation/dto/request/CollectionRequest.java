package org.sitefilm.contentservice.presentation.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CollectionRequest(
        @NotBlank String code,
        String posterUrl,
        Short displayOrder,
        Long externalId,
        Short source,
        @Valid List<TranslationInput> translations,
        @Valid List<ItemInput> items
) {
    public record TranslationInput(
            @NotBlank String locale,
            @NotBlank String name,
            String description
    ) {}

    public record ItemInput(
            @NotNull Long contentId,
            Short displayOrder
    ) {}
}