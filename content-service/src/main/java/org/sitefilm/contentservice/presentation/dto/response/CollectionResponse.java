package org.sitefilm.contentservice.presentation.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.Set;

public record CollectionResponse(
        Long id,
        String code,
        String posterUrl,
        Short displayOrder,
        Long externalId,
        Short source,
        Instant createdAt,
        Instant updatedAt,
        List<TranslationView> translations,
        Set<ItemView> items
) {
    public record TranslationView(String locale, String name, String description) {}

    public record ItemView(Long contentId, Short displayOrder, Instant addedAt) {}
}