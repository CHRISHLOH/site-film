package org.sitefilm.contentservice.infrastructure.persistence.repository;

import org.sitefilm.contentservice.infrastructure.persistence.entity.CollectionItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CollectionItemJpaRepository
        extends JpaRepository<CollectionItemEntity, CollectionItemEntity.Id> {

    List<CollectionItemEntity> findByIdCollectionId(Long collectionId);

    void deleteByIdCollectionId(Long collectionId);
}