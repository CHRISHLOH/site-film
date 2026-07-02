package org.sitefilm.contentservice.infrastructure.persistence.repository;

import org.sitefilm.contentservice.infrastructure.persistence.entity.CollectionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CollectionJpaRepository extends JpaRepository<CollectionEntity, Long> {

    Optional<CollectionEntity> findByCode(String code);
}