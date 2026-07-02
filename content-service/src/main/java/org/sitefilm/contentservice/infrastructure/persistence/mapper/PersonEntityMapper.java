package org.sitefilm.contentservice.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import org.sitefilm.contentservice.domain.person.Person;
import org.sitefilm.contentservice.domain.person.PersonTranslation;
import org.sitefilm.contentservice.infrastructure.persistence.entity.PersonEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.PersonTranslationEntity;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class PersonEntityMapper {

    public PersonEntity toEntity(Person domain, PersonEntity existing) {
        Instant now = Instant.now();
        PersonEntity entity = existing != null ? existing : new PersonEntity();
        if (existing == null) {
            entity.setCreatedAt(domain.getCreatedAt() != null ? domain.getCreatedAt() : now);
        }
        entity.setOriginalName(domain.getOriginalName());
        entity.setBirthDate(domain.getBirthDate());
        entity.setDeathDate(domain.getDeathDate());
        entity.setGender(domain.getGender());
        entity.setBirthPlace(domain.getBirthPlace());
        entity.setKnownAs(domain.getKnownAs());
        entity.setPhotoUrl(domain.getPhotoUrl());
        entity.setExternalId(domain.getExternalId());
        entity.setSource(domain.getSource());
        entity.setUpdatedAt(now);
        return entity;
    }

    public Person toDomain(PersonEntity entity, List<PersonTranslationEntity> translations) {
        return Person.builder()
                .id(entity.getId())
                .originalName(entity.getOriginalName())
                .birthDate(entity.getBirthDate())
                .deathDate(entity.getDeathDate())
                .gender(entity.getGender())
                .birthPlace(entity.getBirthPlace())
                .knownAs(entity.getKnownAs())
                .photoUrl(entity.getPhotoUrl())
                .externalId(entity.getExternalId())
                .source(entity.getSource())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .translations(toTranslations(translations))
                .build();
    }

    private Set<PersonTranslation> toTranslations(List<PersonTranslationEntity> entities) {
        if (entities == null) return new LinkedHashSet<>();
        return entities.stream()
                .map(e -> PersonTranslation.builder()
                        .locale(e.getId().getLocale())
                        .localeName(e.getLocaleName())
                        .biography(e.getBiography())
                        .build())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    public PersonTranslationEntity toTranslationEntity(Long personId, PersonTranslation domain) {
        Instant now = Instant.now();
        return PersonTranslationEntity.builder()
                .id(PersonTranslationEntity.Id.builder()
                        .personId(personId)
                        .locale(domain.getLocale())
                        .build())
                .localeName(domain.getLocaleName())
                .biography(domain.getBiography())
                .createdAt(now)
                .updatedAt(now)
                .build();
    }
}