package org.sitefilm.contentservice.application.dto.collection;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CreateCollectionCommand(
        @NotBlank String code,
        String posterUrl,
        Short displayOrder,
        Long externalId,
        Short source,
        @Valid List<CollectionTranslationInput> translations,
        @Valid List<CollectionItemInput> items
) {
    public record CollectionTranslationInput(
            @NotBlank String locale,
            @NotBlank String name,
            String description
    ) {}

    public record CollectionItemInput(
            @NotNull Long contentId,
            Short displayOrder
    ) {}
}