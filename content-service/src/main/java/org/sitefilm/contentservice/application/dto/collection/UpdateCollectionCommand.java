package org.sitefilm.contentservice.application.dto.collection;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record UpdateCollectionCommand(
        @NotBlank String code,
        String posterUrl,
        Short displayOrder,
        Long externalId,
        Short source,
        @Valid List<CreateCollectionCommand.CollectionTranslationInput> translations,
        @Valid List<CreateCollectionCommand.CollectionItemInput> items
) {}