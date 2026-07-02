package org.sitefilm.contentservice.presentation.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.Set;

public record FranchiseResponse(
        Long id,
        String code,
        Long parentFranchiseId,
        Short sortOrder,
        String posterUrl,
        Integer depth,
        Long externalId,
        String source,
        Instant createdAt,
        Instant updatedAt,
        List<TranslationView> translations,
        Set<WatchOrderView> watchOrders
) {
    public record TranslationView(String locale, String name, String description, String tagline) {}

    public record WatchOrderView(
            Long id,
            String code,
            String name,
            String description,
            Set<WatchOrderItemView> items
    ) {
        public record WatchOrderItemView(Long contentId, Integer position, Boolean isOptional, String notes) {}
    }
}