package org.sitefilm.contentservice.presentation.mapper;

import org.springframework.stereotype.Component;

import org.sitefilm.contentservice.domain.award.AwardNomination;
import org.sitefilm.contentservice.domain.award.AwardNominationPerson;
import org.sitefilm.contentservice.domain.award.AwardNominationTranslation;
import org.sitefilm.contentservice.presentation.dto.response.NominationResponse;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class NominationResponseMapper {

    public NominationResponse toResponse(AwardNomination nomination) {
        return new NominationResponse(
                nomination.getId(),
                nomination.getCategoryId(),
                nomination.getContentId(),
                nomination.getWorkTitle(),
                nomination.getYear(),
                nomination.getEditionNumber(),
                nomination.getIsWinner(),
                nomination.getCeremonyDate(),
                nomination.getNotes(),
                nomination.getCreatedAt(),
                toTranslationViews(nomination.getTranslations()),
                toPersonViews(nomination.getPersons())
        );
    }

    private List<NominationResponse.NominationTranslationView> toTranslationViews(
            Set<AwardNominationTranslation> translations) {
        if (translations == null) return List.of();
        return translations.stream()
                .map(t -> new NominationResponse.NominationTranslationView(
                        t.getLocale(), t.getWorkTitle(), t.getNotes()))
                .collect(Collectors.toList());
    }

    private Set<NominationResponse.NominationPersonView> toPersonViews(
            Set<AwardNominationPerson> persons) {
        if (persons == null) return Set.of();
        return persons.stream()
                .map(p -> new NominationResponse.NominationPersonView(
                        p.getPersonId(), p.getCareerId(), p.getDisplayOrder()))
                .collect(Collectors.toSet());
    }
}