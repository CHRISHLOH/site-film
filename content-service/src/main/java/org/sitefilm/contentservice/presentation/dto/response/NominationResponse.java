package org.sitefilm.contentservice.presentation.dto.response;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public record NominationResponse(
        Long id,
        Long categoryId,
        Long contentId,
        String workTitle,
        Integer year,
        Integer editionNumber,
        Boolean isWinner,
        LocalDate ceremonyDate,
        String notes,
        Instant createdAt,
        List<NominationTranslationView> translations,
        Set<NominationPersonView> persons
) {
    public record NominationTranslationView(String locale, String workTitle, String notes) {}

    public record NominationPersonView(Long personId, Long careerId, Integer displayOrder) {}
}