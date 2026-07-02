package org.sitefilm.contentservice.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import org.sitefilm.contentservice.domain.relation.ContentPerson;
import org.sitefilm.contentservice.infrastructure.persistence.entity.ContentPersonEntity;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class ContentPersonEntityMapper {

    public ContentPersonEntity toEntity(ContentPerson domain, ContentPersonEntity existing) {
        Instant now = Instant.now();
        ContentPersonEntity entity = existing != null ? existing : new ContentPersonEntity();
        entity.setId(ContentPersonEntity.Id.builder()
                .contentId(domain.getContentId())
                .personId(domain.getPersonId())
                .careerId(domain.getCareerId())
                .build());
        entity.setCharacterName(domain.getCharacterName());
        entity.setDisplayOrderInContent(domain.getDisplayOrderInContent());
        if (existing == null) {
            entity.setCreatedAt(now);
        }
        entity.setUpdatedAt(now);
        return entity;
    }

    public ContentPerson toDomain(ContentPersonEntity entity) {
        return ContentPerson.builder()
                .contentId(entity.getId().getContentId())
                .personId(entity.getId().getPersonId())
                .careerId(entity.getId().getCareerId())
                .characterName(entity.getCharacterName())
                .displayOrderInContent(entity.getDisplayOrderInContent())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public List<ContentPerson> toDomainList(List<ContentPersonEntity> entities) {
        if (entities == null) return List.of();
        return entities.stream().filter(Objects::nonNull).map(this::toDomain).collect(Collectors.toList());
    }
}