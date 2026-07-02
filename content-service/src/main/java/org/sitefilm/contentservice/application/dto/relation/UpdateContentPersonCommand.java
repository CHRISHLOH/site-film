package org.sitefilm.contentservice.application.dto.relation;

import jakarta.validation.constraints.NotNull;

public record UpdateContentPersonCommand(
        @NotNull String characterName,
        @NotNull Short displayOrderInContent
) {}