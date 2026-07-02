package org.sitefilm.contentservice.presentation.mapper;

import org.springframework.stereotype.Component;

import org.sitefilm.contentservice.domain.franchise.Franchise;
import org.sitefilm.contentservice.domain.franchise.FranchiseTranslation;
import org.sitefilm.contentservice.domain.franchise.WatchOrder;
import org.sitefilm.contentservice.domain.franchise.WatchOrderItem;
import org.sitefilm.contentservice.presentation.dto.response.FranchiseResponse;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class FranchiseResponseMapper {

    public FranchiseResponse toResponse(Franchise franchise) {
        return new FranchiseResponse(
                franchise.getId(),
                franchise.getCode(),
                franchise.getParentFranchiseId(),
                franchise.getSortOrder(),
                franchise.getPosterUrl(),
                franchise.getDepth(),
                franchise.getExternalId(),
                franchise.getSource(),
                franchise.getCreatedAt(),
                franchise.getUpdatedAt(),
                toTranslationViews(franchise.getTranslations()),
                toWatchOrderViews(franchise.getWatchOrders())
        );
    }

    private List<FranchiseResponse.TranslationView> toTranslationViews(
            Set<FranchiseTranslation> translations) {
        if (translations == null) return List.of();
        return translations.stream()
                .map(t -> new FranchiseResponse.TranslationView(
                        t.getLocale(), t.getName(), t.getDescription(), t.getTagline()))
                .collect(Collectors.toList());
    }

    private Set<FranchiseResponse.WatchOrderView> toWatchOrderViews(Set<WatchOrder> watchOrders) {
        if (watchOrders == null) return Set.of();
        return watchOrders.stream()
                .map(o -> new FranchiseResponse.WatchOrderView(
                        o.getId(), o.getCode(), o.getName(), o.getDescription(),
                        toItemViews(o.getItems())))
                .collect(Collectors.toSet());
    }

    private Set<FranchiseResponse.WatchOrderView.WatchOrderItemView> toItemViews(
            Set<WatchOrderItem> items) {
        if (items == null) return Set.of();
        return items.stream()
                .map(i -> new FranchiseResponse.WatchOrderView.WatchOrderItemView(
                        i.getContentId(), i.getPosition(), i.getIsOptional(), i.getNotes()))
                .collect(Collectors.toSet());
    }
}