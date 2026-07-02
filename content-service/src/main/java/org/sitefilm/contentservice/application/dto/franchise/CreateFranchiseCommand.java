package org.sitefilm.contentservice.application.dto.franchise;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record CreateFranchiseCommand(
        @NotBlank String code,
        Long parentFranchiseId,
        Short sortOrder,
        String posterUrl,
        Long externalId,
        String source,
        @Valid List<FranchiseTranslationInput> translations,
        @Valid List<WatchOrderInput> watchOrders
) {
    public record FranchiseTranslationInput(
            @jakarta.validation.constraints.NotBlank String locale,
            @jakarta.validation.constraints.NotBlank String name,
            String description,
            String tagline
    ) {}

    public record WatchOrderInput(
            @jakarta.validation.constraints.NotBlank String code,
            String name,
            String description,
            @Valid List<WatchOrderItemInput> items
    ) {}

    public record WatchOrderItemInput(
            @jakarta.validation.constraints.NotNull Long contentId,
            @jakarta.validation.constraints.NotNull Integer position,
            Boolean isOptional,
            String notes
    ) {}
}