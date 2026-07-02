package org.sitefilm.contentservice.application.service;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.dto.franchise.CreateFranchiseCommand;
import org.sitefilm.contentservice.application.dto.franchise.UpdateFranchiseCommand;
import org.sitefilm.contentservice.domain.franchise.Franchise;
import org.sitefilm.contentservice.domain.franchise.FranchiseTranslation;
import org.sitefilm.contentservice.domain.franchise.WatchOrder;
import org.sitefilm.contentservice.domain.franchise.WatchOrderItem;
import org.sitefilm.contentservice.domain.port.out.DeleteFranchisePort;
import org.sitefilm.contentservice.domain.port.out.LoadFranchisePort;
import org.sitefilm.contentservice.domain.port.out.SaveFranchisePort;
import org.sitefilm.contentservice.presentation.advice.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class FranchiseCommandService {

    private final LoadFranchisePort loadFranchisePort;
    private final SaveFranchisePort saveFranchisePort;
    private final DeleteFranchisePort deleteFranchisePort;

    public Franchise create(CreateFranchiseCommand cmd) {
        Franchise franchise = Franchise.builder()
                .code(cmd.code())
                .parentFranchiseId(cmd.parentFranchiseId())
                .sortOrder(cmd.sortOrder())
                .posterUrl(cmd.posterUrl())
                .externalId(cmd.externalId())
                .source(cmd.source())
                .translations(toTranslations(cmd.translations()))
                .watchOrders(toWatchOrders(cmd.watchOrders()))
                .build();
        return saveFranchisePort.save(franchise);
    }

    public Franchise update(Long id, UpdateFranchiseCommand cmd) {
        Franchise existing = loadFranchisePort.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Franchise", id));

        existing.setCode(cmd.code());
        existing.setParentFranchiseId(cmd.parentFranchiseId());
        existing.setSortOrder(cmd.sortOrder());
        existing.setPosterUrl(cmd.posterUrl());
        existing.setExternalId(cmd.externalId());
        existing.setSource(cmd.source());
        existing.replaceTranslations(toTranslations(cmd.translations()));
        existing.replaceWatchOrders(toWatchOrders(cmd.watchOrders()));

        return saveFranchisePort.save(existing);
    }

    public void delete(Long id) {
        deleteFranchisePort.deleteById(id);
    }

    private Set<FranchiseTranslation> toTranslations(
            List<CreateFranchiseCommand.FranchiseTranslationInput> inputs) {
        if (inputs == null) return new LinkedHashSet<>();
        return inputs.stream()
                .map(i -> FranchiseTranslation.builder()
                        .locale(i.locale())
                        .name(i.name())
                        .description(i.description())
                        .tagline(i.tagline())
                        .build())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private Set<WatchOrder> toWatchOrders(List<CreateFranchiseCommand.WatchOrderInput> inputs) {
        if (inputs == null) return new LinkedHashSet<>();
        return inputs.stream()
                .map(i -> WatchOrder.builder()
                        .code(i.code())
                        .name(i.name())
                        .description(i.description())
                        .items(toOrderItems(i.items()))
                        .build())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private Set<WatchOrderItem> toOrderItems(List<CreateFranchiseCommand.WatchOrderItemInput> inputs) {
        if (inputs == null) return new LinkedHashSet<>();
        return inputs.stream()
                .map(i -> WatchOrderItem.builder()
                        .contentId(i.contentId())
                        .position(i.position())
                        .isOptional(i.isOptional())
                        .notes(i.notes())
                        .build())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}