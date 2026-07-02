package org.sitefilm.contentservice.presentation.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record FranchiseRequest(
        @NotBlank String code,
        Long parentFranchiseId,
        Short sortOrder,
        String posterUrl,
        Long externalId,
        String source,
        @Valid List<TranslationInput> translations,
        @Valid List<WatchOrderInput> watchOrders
) {
    public record TranslationInput(
            @NotBlank String locale,
            @NotBlank String name,
            String description,
            String tagline
    ) {}

    public record WatchOrderInput(
            @NotBlank String code,
            String name,
            String description,
            @Valid List<OrderItemInput> items
    ) {}

    public record OrderItemInput(
            @NotNull Long contentId,
            @NotNull Integer position,
            Boolean isOptional,
            String notes
    ) {}
}