package org.sitefilm.contentservice.application.dto.franchise;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record UpdateFranchiseCommand(
        @NotBlank String code,
        Long parentFranchiseId,
        Short sortOrder,
        String posterUrl,
        Long externalId,
        String source,
        @Valid List<CreateFranchiseCommand.FranchiseTranslationInput> translations,
        @Valid List<CreateFranchiseCommand.WatchOrderInput> watchOrders
) {}