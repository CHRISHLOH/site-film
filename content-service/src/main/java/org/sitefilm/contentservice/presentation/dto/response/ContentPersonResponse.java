package org.sitefilm.contentservice.presentation.dto.response;

import java.time.Instant;

public record ContentPersonResponse(
        Long contentId,
        Long personId,
        Long careerId,
        String characterName,
        Short displayOrderInContent,
        Instant createdAt,
        Instant updatedAt
) {}