package org.sitefilm.contentservice.presentation.dto.response;

import java.time.Instant;
import java.util.Map;
import java.util.Set;

public record AwardResponse(
        Long id,
        String machineName,
        String logoUrl,
        Long countryId,
        Integer foundedYear,
        Map<String, String> translations,
        Instant createdAt,
        Set<CategoryView> categories
) {
    public record CategoryView(Long id, String machineName, Map<String, String> translations) {}
}