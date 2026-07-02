package org.sitefilm.contentservice.infrastructure.persistence.repository;

import org.sitefilm.contentservice.infrastructure.persistence.entity.CollectionTranslationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CollectionTranslationJpaRepository
        extends JpaRepository<CollectionTranslationEntity, CollectionTranslationEntity.Id> {

    List<CollectionTranslationEntity> findByIdCollectionId(Long collectionId);

    void deleteByIdCollectionId(Long collectionId);
}