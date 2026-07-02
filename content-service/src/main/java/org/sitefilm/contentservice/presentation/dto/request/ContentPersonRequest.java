package org.sitefilm.contentservice.presentation.dto.request;

import jakarta.validation.constraints.NotNull;

public record ContentPersonRequest(
        @NotNull Long contentId,
        @NotNull Long personId,
        @NotNull Long careerId,
        String characterName,
        Short displayOrderInContent
) {}