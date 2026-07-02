package org.sitefilm.contentservice.presentation.dto.request;

import jakarta.validation.constraints.NotNull;

public record ContentPersonUpdateRequest(
        @NotNull String characterName,
        @NotNull Short displayOrderInContent
) {}