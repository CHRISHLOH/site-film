package org.sitefilm.contentservice.application.dto.relation;

import jakarta.validation.constraints.NotNull;

public record AssignContentPersonCommand(
        @NotNull Long contentId,
        @NotNull Long personId,
        @NotNull Long careerId,
        String characterName,
        Short displayOrderInContent
) {}