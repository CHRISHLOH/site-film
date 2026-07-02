package org.sitefilm.contentservice.application.service;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.application.dto.collection.CreateCollectionCommand;
import org.sitefilm.contentservice.application.dto.collection.UpdateCollectionCommand;
import org.sitefilm.contentservice.domain.collection.Collection;
import org.sitefilm.contentservice.domain.collection.CollectionItem;
import org.sitefilm.contentservice.domain.collection.CollectionTranslation;
import org.sitefilm.contentservice.domain.port.out.DeleteCollectionPort;
import org.sitefilm.contentservice.domain.port.out.LoadCollectionPort;
import org.sitefilm.contentservice.domain.port.out.SaveCollectionPort;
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
public class CollectionCommandService {

    private final LoadCollectionPort loadCollectionPort;
    private final SaveCollectionPort saveCollectionPort;
    private final DeleteCollectionPort deleteCollectionPort;

    public Collection create(CreateCollectionCommand cmd) {
        Collection collection = Collection.builder()
                .code(cmd.code())
                .posterUrl(cmd.posterUrl())
                .displayOrder(cmd.displayOrder())
                .externalId(cmd.externalId())
                .source(cmd.source())
                .translations(toTranslations(cmd.translations()))
                .items(toItems(cmd.items()))
                .build();
        return saveCollectionPort.save(collection);
    }

    public Collection update(Long id, UpdateCollectionCommand cmd) {
        Collection existing = loadCollectionPort.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Collection", id));

        existing.setCode(cmd.code());
        existing.setPosterUrl(cmd.posterUrl());
        existing.setDisplayOrder(cmd.displayOrder());
        existing.setExternalId(cmd.externalId());
        existing.setSource(cmd.source());
        existing.replaceTranslations(toTranslations(cmd.translations()));
        existing.replaceItems(toItems(cmd.items()));

        return saveCollectionPort.save(existing);
    }

    public void delete(Long id) {
        deleteCollectionPort.deleteById(id);
    }

    private Set<CollectionTranslation> toTranslations(
            List<CreateCollectionCommand.CollectionTranslationInput> inputs) {
        if (inputs == null) return new LinkedHashSet<>();
        return inputs.stream()
                .map(i -> CollectionTranslation.builder()
                        .locale(i.locale())
                        .name(i.name())
                        .description(i.description())
                        .build())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private Set<CollectionItem> toItems(List<CreateCollectionCommand.CollectionItemInput> inputs) {
        if (inputs == null) return new LinkedHashSet<>();
        return inputs.stream()
                .map(i -> CollectionItem.builder()
                        .contentId(i.contentId())
                        .displayOrder(i.displayOrder())
                        .build())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}