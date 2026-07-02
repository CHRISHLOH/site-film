package org.sitefilm.contentservice.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import org.sitefilm.contentservice.domain.award.Award;
import org.sitefilm.contentservice.domain.award.AwardCategory;
import org.sitefilm.contentservice.domain.award.AwardNomination;
import org.sitefilm.contentservice.domain.award.AwardNominationPerson;
import org.sitefilm.contentservice.domain.award.AwardNominationTranslation;
import org.sitefilm.contentservice.infrastructure.persistence.entity.AwardCategoryEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.AwardEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.AwardNominationEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.AwardNominationPersonEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.AwardNominationTranslationEntity;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class AwardEntityMapper {

    public AwardEntity toEntity(Award domain, AwardEntity existing) {
        AwardEntity entity = existing != null ? existing : new AwardEntity();
        entity.setMachineName(domain.getMachineName());
        entity.setLogoUrl(domain.getLogoUrl());
        entity.setCountryId(domain.getCountryId());
        entity.setFoundedYear(domain.getFoundedYear());
        entity.setTranslations(domain.getTranslations());
        return entity;
    }

    public Award toDomain(AwardEntity entity, List<AwardCategoryEntity> categories) {
        return Award.builder()
                .id(entity.getId())
                .machineName(entity.getMachineName())
                .logoUrl(entity.getLogoUrl())
                .countryId(entity.getCountryId())
                .foundedYear(entity.getFoundedYear())
                .translations(entity.getTranslations())
                .createdAt(entity.getCreatedAt())
                .categories(toCategories(categories))
                .build();
    }

    public AwardCategoryEntity toCategoryEntity(Long awardId, AwardCategory domain, AwardCategoryEntity existing) {
        AwardCategoryEntity entity = existing != null ? existing : new AwardCategoryEntity();
        entity.setAwardId(awardId);
        entity.setMachineName(domain.getMachineName());
        entity.setTranslations(domain.getTranslations());
        return entity;
    }

    public AwardCategory toCategoryDomain(AwardCategoryEntity entity) {
        return AwardCategory.builder()
                .id(entity.getId())
                .awardId(entity.getAwardId())
                .machineName(entity.getMachineName())
                .translations(entity.getTranslations())
                .build();
    }

    public AwardNominationEntity toNominationEntity(AwardNomination domain, AwardNominationEntity existing) {
        AwardNominationEntity entity = existing != null ? existing : new AwardNominationEntity();
        entity.setCategoryId(domain.getCategoryId());
        entity.setContentId(domain.getContentId());
        entity.setWorkTitle(domain.getWorkTitle());
        entity.setYear(domain.getYear());
        entity.setEditionNumber(domain.getEditionNumber());
        entity.setIsWinner(domain.getIsWinner());
        entity.setCeremonyDate(domain.getCeremonyDate());
        entity.setNotes(domain.getNotes());
        return entity;
    }

    public AwardNomination toNominationDomain(AwardNominationEntity entity,
                                                List<AwardNominationTranslationEntity> translations,
                                                List<AwardNominationPersonEntity> persons) {
        return AwardNomination.builder()
                .id(entity.getId())
                .categoryId(entity.getCategoryId())
                .contentId(entity.getContentId())
                .workTitle(entity.getWorkTitle())
                .year(entity.getYear())
                .editionNumber(entity.getEditionNumber())
                .isWinner(entity.getIsWinner())
                .ceremonyDate(entity.getCeremonyDate())
                .notes(entity.getNotes())
                .createdAt(entity.getCreatedAt())
                .translations(toNominationTranslations(translations))
                .persons(toNominationPersons(persons))
                .build();
    }

    public AwardNominationTranslationEntity toNominationTranslationEntity(
            Long nominationId, AwardNominationTranslation domain) {
        return AwardNominationTranslationEntity.builder()
                .id(AwardNominationTranslationEntity.Id.builder()
                        .nominationId(nominationId)
                        .locale(domain.getLocale())
                        .build())
                .workTitle(domain.getWorkTitle())
                .notes(domain.getNotes())
                .build();
    }

    public AwardNominationPersonEntity toNominationPersonEntity(
            Long nominationId, AwardNominationPerson domain) {
        return AwardNominationPersonEntity.builder()
                .id(AwardNominationPersonEntity.Id.builder()
                        .nominationId(nominationId)
                        .personId(domain.getPersonId())
                        .build())
                .careerId(domain.getCareerId())
                .displayOrder(domain.getDisplayOrder())
                .build();
    }

    private Set<AwardCategory> toCategories(List<AwardCategoryEntity> entities) {
        if (entities == null) return new LinkedHashSet<>();
        return entities.stream().map(this::toCategoryDomain)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private Set<AwardNominationTranslation> toNominationTranslations(
            List<AwardNominationTranslationEntity> entities) {
        if (entities == null) return new LinkedHashSet<>();
        return entities.stream()
                .map(e -> AwardNominationTranslation.builder()
                        .locale(e.getId().getLocale())
                        .workTitle(e.getWorkTitle())
                        .notes(e.getNotes())
                        .build())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private Set<AwardNominationPerson> toNominationPersons(List<AwardNominationPersonEntity> entities) {
        if (entities == null) return new LinkedHashSet<>();
        return entities.stream()
                .map(e -> AwardNominationPerson.builder()
                        .personId(e.getId().getPersonId())
                        .careerId(e.getCareerId())
                        .displayOrder(e.getDisplayOrder())
                        .build())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}