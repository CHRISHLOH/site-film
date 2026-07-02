package org.sitefilm.contentservice.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.sitefilm.contentservice.domain.collection.Collection;
import org.sitefilm.contentservice.domain.collection.CollectionItem;
import org.sitefilm.contentservice.domain.collection.CollectionTranslation;
import org.sitefilm.contentservice.domain.port.out.DeleteCollectionPort;
import org.sitefilm.contentservice.domain.port.out.LoadCollectionPort;
import org.sitefilm.contentservice.domain.port.out.SaveCollectionPort;
import org.sitefilm.contentservice.infrastructure.persistence.entity.CollectionEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.CollectionItemEntity;
import org.sitefilm.contentservice.infrastructure.persistence.entity.CollectionTranslationEntity;
import org.sitefilm.contentservice.infrastructure.persistence.mapper.CollectionEntityMapper;
import org.sitefilm.contentservice.infrastructure.persistence.repository.CollectionItemJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.CollectionJpaRepository;
import org.sitefilm.contentservice.infrastructure.persistence.repository.CollectionTranslationJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Transactional
public class CollectionPersistenceAdapter
        implements LoadCollectionPort, SaveCollectionPort, DeleteCollectionPort {

    private final CollectionJpaRepository collectionJpaRepository;
    private final CollectionTranslationJpaRepository translationJpaRepository;
    private final CollectionItemJpaRepository itemJpaRepository;
    private final CollectionEntityMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public Optional<Collection> findById(Long id) {
        return collectionJpaRepository.findById(id).map(this::loadAggregate);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Collection> findAll() {
        return collectionJpaRepository.findAll().stream().map(this::loadAggregate).toList();
    }

    @Override
    public Collection save(Collection collection) {
        CollectionEntity existing = collection.getId() == null
                ? null
                : collectionJpaRepository.findById(collection.getId()).orElse(null);
        CollectionEntity saved = collectionJpaRepository.save(mapper.toEntity(collection, existing));
        Long collectionId = saved.getId();

        saveTranslations(collectionId, collection.getTranslations());
        saveItems(collectionId, collection.getItems());

        return loadAggregate(saved);
    }

    @Override
    public void deleteById(Long id) {
        if (id == null || !collectionJpaRepository.existsById(id)) {
            return;
        }
        translationJpaRepository.deleteByIdCollectionId(id);
        itemJpaRepository.deleteByIdCollectionId(id);
        collectionJpaRepository.deleteById(id);
    }

    private Collection loadAggregate(CollectionEntity entity) {
        List<CollectionTranslationEntity> translations =
                translationJpaRepository.findByIdCollectionId(entity.getId());
        List<CollectionItemEntity> items =
                itemJpaRepository.findByIdCollectionId(entity.getId());
        return mapper.toDomain(entity, translations, items);
    }

    private void saveTranslations(Long collectionId, Set<CollectionTranslation> translations) {
        translationJpaRepository.deleteByIdCollectionId(collectionId);
        if (translations == null || translations.isEmpty()) {
            return;
        }
        List<CollectionTranslationEntity> entities = translations.stream()
                .map(t -> mapper.toTranslationEntity(collectionId, t))
                .toList();
        translationJpaRepository.saveAll(entities);
    }

    private void saveItems(Long collectionId, Set<CollectionItem> items) {
        itemJpaRepository.deleteByIdCollectionId(collectionId);
        if (items == null || items.isEmpty()) {
            return;
        }
        List<CollectionItemEntity> entities = items.stream()
                .map(i -> mapper.toItemEntity(collectionId, i))
                .toList();
        itemJpaRepository.saveAll(entities);
    }
}