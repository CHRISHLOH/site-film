package org.sitefilm.contentservice.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import org.sitefilm.contentservice.domain.franchise.Franchise;
import org.sitefilm.contentservice.domain.franchise.FranchiseTranslation;
import org.sitefilm.contentservice.domain.franchise.WatchOrder;
import org.sitefilm.contentservice.domain.franchise.WatchOrderItem;
import org.sitefilm.contentservice.infrastructure.persistence.entity.FranchiseEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.FranchiseTranslationEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.FranchiseWatchOrderEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.FranchiseWatchOrderItemEntity;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class FranchiseEntityMapper {

    public FranchiseEntity toEntity(Franchise domain, FranchiseEntity existing) {
        Instant now = Instant.now();
        FranchiseEntity entity = existing != null ? existing : new FranchiseEntity();
        entity.setCode(domain.getCode());
        entity.setParentFranchiseId(domain.getParentFranchiseId());
        entity.setSortOrder(domain.getSortOrder());
        entity.setPosterUrl(domain.getPosterUrl());
        entity.setDepth(domain.getDepth() != null ? domain.getDepth() : 0);
        entity.setExternalId(domain.getExternalId());
        entity.setSource(domain.getSource());
        entity.setUpdatedAt(now);
        return entity;
    }

    public Franchise toDomain(FranchiseEntity entity,
                               List<FranchiseTranslationEntity> translations,
                               List<FranchiseWatchOrderEntity> watchOrders,
                               Map<Long, List<FranchiseWatchOrderItemEntity>> watchOrderItemsByOrder) {
        return Franchise.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .parentFranchiseId(entity.getParentFranchiseId())
                .sortOrder(entity.getSortOrder())
                .posterUrl(entity.getPosterUrl())
                .depth(entity.getDepth())
                .externalId(entity.getExternalId())
                .source(entity.getSource())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .translations(toTranslations(translations))
                .watchOrders(toWatchOrders(watchOrders, watchOrderItemsByOrder))
                .build();
    }

    public FranchiseTranslationEntity toTranslationEntity(Long franchiseId, FranchiseTranslation domain) {
        return FranchiseTranslationEntity.builder()
                .id(FranchiseTranslationEntity.Id.builder()
                        .franchiseId(franchiseId)
                        .locale(domain.getLocale())
                        .build())
                .name(domain.getName())
                .description(domain.getDescription())
                .tagline(domain.getTagline())
                .build();
    }

    public FranchiseWatchOrderEntity toWatchOrderEntity(Long franchiseId, WatchOrder domain,
                                                         FranchiseWatchOrderEntity existing) {
        Instant now = Instant.now();
        FranchiseWatchOrderEntity entity = existing != null ? existing : new FranchiseWatchOrderEntity();
        entity.setFranchiseId(franchiseId);
        entity.setCode(domain.getCode());
        entity.setName(domain.getName());
        entity.setDescription(domain.getDescription());
        return entity;
    }

    public FranchiseWatchOrderItemEntity toItemEntity(Long watchOrderId, WatchOrderItem domain) {
        return FranchiseWatchOrderItemEntity.builder()
                .id(FranchiseWatchOrderItemEntity.Id.builder()
                        .watchOrderId(watchOrderId)
                        .contentId(domain.getContentId())
                        .build())
                .position(domain.getPosition())
                .isOptional(domain.getIsOptional())
                .notes(domain.getNotes())
                .build();
    }

    private Set<FranchiseTranslation> toTranslations(List<FranchiseTranslationEntity> entities) {
        if (entities == null) return new LinkedHashSet<>();
        return entities.stream()
                .map(e -> FranchiseTranslation.builder()
                        .locale(e.getId().getLocale())
                        .name(e.getName())
                        .description(e.getDescription())
                        .tagline(e.getTagline())
                        .build())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private Set<WatchOrder> toWatchOrders(List<FranchiseWatchOrderEntity> entities,
                                          Map<Long, List<FranchiseWatchOrderItemEntity>> itemsByOrder) {
        if (entities == null) return new LinkedHashSet<>();
        return entities.stream()
                .map(e -> WatchOrder.builder()
                        .id(e.getId())
                        .franchiseId(e.getFranchiseId())
                        .code(e.getCode())
                        .name(e.getName())
                        .description(e.getDescription())
                        .items(toOrderItems(itemsByOrder.getOrDefault(e.getId(), List.of())))
                        .build())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private Set<WatchOrderItem> toOrderItems(List<FranchiseWatchOrderItemEntity> entities) {
        if (entities == null) return new LinkedHashSet<>();
        return entities.stream()
                .map(e -> WatchOrderItem.builder()
                        .contentId(e.getId().getContentId())
                        .position(e.getPosition())
                        .isOptional(e.getIsOptional())
                        .notes(e.getNotes())
                        .build())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}