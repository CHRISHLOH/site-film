package org.sitefilm.contentservice.presentation.mapper;

import org.springframework.stereotype.Component;

import org.sitefilm.contentservice.domain.collection.Collection;
import org.sitefilm.contentservice.domain.collection.CollectionItem;
import org.sitefilm.contentservice.domain.collection.CollectionTranslation;
import org.sitefilm.contentservice.presentation.dto.response.CollectionResponse;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class CollectionResponseMapper {

    public CollectionResponse toResponse(Collection collection) {
        return new CollectionResponse(
                collection.getId(),
                collection.getCode(),
                collection.getPosterUrl(),
                collection.getDisplayOrder(),
                collection.getExternalId(),
                collection.getSource(),
                collection.getCreatedAt(),
                collection.getUpdatedAt(),
                toTranslationViews(collection.getTranslations()),
                toItemViews(collection.getItems())
        );
    }

    private List<CollectionResponse.TranslationView> toTranslationViews(
            Set<CollectionTranslation> translations) {
        if (translations == null) return List.of();
        return translations.stream()
                .map(t -> new CollectionResponse.TranslationView(t.getLocale(), t.getName(), t.getDescription()))
                .collect(Collectors.toList());
    }

    private Set<CollectionResponse.ItemView> toItemViews(Set<CollectionItem> items) {
        if (items == null) return Set.of();
        return items.stream()
                .map(i -> new CollectionResponse.ItemView(i.getContentId(), i.getDisplayOrder(), i.getAddedAt()))
                .collect(Collectors.toSet());
    }
}