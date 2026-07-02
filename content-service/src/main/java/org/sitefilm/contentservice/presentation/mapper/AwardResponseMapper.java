package org.sitefilm.contentservice.presentation.mapper;

import org.springframework.stereotype.Component;

import org.sitefilm.contentservice.domain.award.Award;
import org.sitefilm.contentservice.domain.award.AwardCategory;
import org.sitefilm.contentservice.presentation.dto.response.AwardResponse;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public class AwardResponseMapper {

    public AwardResponse toResponse(Award award) {
        return new AwardResponse(
                award.getId(),
                award.getMachineName(),
                award.getLogoUrl(),
                award.getCountryId(),
                award.getFoundedYear(),
                award.getTranslations(),
                award.getCreatedAt(),
                toCategoryViews(award.getCategories())
        );
    }

    private Set<AwardResponse.CategoryView> toCategoryViews(Set<AwardCategory> categories) {
        if (categories == null) return Set.of();
        return categories.stream()
                .map(c -> new AwardResponse.CategoryView(c.getId(), c.getMachineName(), c.getTranslations()))
                .collect(Collectors.toSet());
    }
}