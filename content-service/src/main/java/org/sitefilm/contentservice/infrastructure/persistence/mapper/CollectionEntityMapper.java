package org.sitefilm.contentservice.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import org.sitefilm.contentservice.domain.collection.Collection;
import org.sitefilm.contentservice.domain.collection.CollectionItem;
import org.sitefilm.contentservice.domain.collection.CollectionTranslation;
import org.sitefilm.contentservice.infrastructure.persistence.entity.CollectionEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.CollectionItemEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.CollectionTranslationEntity;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class CollectionEntityMapper {

    public CollectionEntity toEntity(Collection domain, CollectionEntity existing) {
        Instant now = Instant.now();
        CollectionEntity entity = existing != null ? existing : new CollectionEntity();
        entity.setCode(domain.getCode());
        entity.setPosterUrl(domain.getPosterUrl());
        entity.setDisplayOrder(domain.getDisplayOrder());
        entity.setExternalId(domain.getExternalId());
        entity.setSource(domain.getSource());
        entity.setUpdatedAt(now);
        return entity;
    }

    public Collection toDomain(CollectionEntity entity,
                               List<CollectionTranslationEntity> translations,
                               List<CollectionItemEntity> items) {
        return Collection.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .posterUrl(entity.getPosterUrl())
                .displayOrder(entity.getDisplayOrder())
                .externalId(entity.getExternalId())
                .source(entity.getSource())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .translations(toTranslations(translations))
                .items(toItems(items))
                .build();
    }

    public CollectionTranslationEntity toTranslationEntity(Long collectionId, CollectionTranslation domain) {
        Instant now = Instant.now();
        return CollectionTranslationEntity.builder()
                .id(CollectionTranslationEntity.Id.builder()
                        .collectionId(collectionId)
                        .locale(domain.getLocale())
                        .build())
                .name(domain.getName())
                .description(domain.getDescription())
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public CollectionItemEntity toItemEntity(Long collectionId, CollectionItem domain) {
        return CollectionItemEntity.builder()
                .id(CollectionItemEntity.Id.builder()
                        .collectionId(collectionId)
                        .contentId(domain.getContentId())
                        .build())
                .displayOrder(domain.getDisplayOrder() != null ? domain.getDisplayOrder() : (short) 0)
                .addedAt(domain.getAddedAt() != null ? domain.getAddedAt() : Instant.now())
                .build();
    }

    private Set<CollectionTranslation> toTranslations(List<CollectionTranslationEntity> entities) {
        if (entities == null) return new LinkedHashSet<>();
        return entities.stream()
                .map(e -> CollectionTranslation.builder()
                        .locale(e.getId().getLocale())
                        .name(e.getName())
                        .description(e.getDescription())
                        .build())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private Set<CollectionItem> toItems(List<CollectionItemEntity> entities) {
        if (entities == null) return new LinkedHashSet<>();
        return entities.stream()
                .map(e -> CollectionItem.builder()
                        .contentId(e.getId().getContentId())
                        .displayOrder(e.getDisplayOrder())
                        .addedAt(e.getAddedAt())
                        .build())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}