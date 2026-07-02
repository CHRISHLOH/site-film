package org.sitefilm.contentservice.presentation.mapper;

import org.springframework.stereotype.Component;

import org.sitefilm.contentservice.domain.person.Person;
import org.sitefilm.contentservice.domain.person.PersonTranslation;
import org.sitefilm.contentservice.presentation.dto.response.PersonResponse;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class PersonResponseMapper {

    public PersonResponse toResponse(Person person) {
        return new PersonResponse(
                person.getId(),
                person.getOriginalName(),
                person.getGender() != null ? person.getGender().name() : null,
                person.getBirthDate(),
                person.getDeathDate(),
                person.getBirthPlace(),
                person.getKnownAs(),
                person.getPhotoUrl(),
                person.getExternalId(),
                person.getSource() != null ? person.getSource().name() : null,
                person.getCreatedAt(),
                person.getUpdatedAt(),
                Set.of(),
                toTranslationViews(person.getTranslations())
        );
    }

    private List<PersonResponse.TranslationView> toTranslationViews(Set<PersonTranslation> translations) {
        if (translations == null) return List.of();
        return translations.stream()
                .map(t -> new PersonResponse.TranslationView(t.getLocale(), t.getLocaleName(), t.getBiography()))
                .collect(Collectors.toList());
    }
}