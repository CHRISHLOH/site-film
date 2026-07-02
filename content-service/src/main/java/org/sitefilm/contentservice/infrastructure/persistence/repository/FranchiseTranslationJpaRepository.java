package org.sitefilm.contentservice.infrastructure.persistence.repository;

import org.sitefilm.contentservice.infrastructure.persistence.entity.FranchiseTranslationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FranchiseTranslationJpaRepository
        extends JpaRepository<FranchiseTranslationEntity, FranchiseTranslationEntity.Id> {

    List<FranchiseTranslationEntity> findByIdFranchiseId(Long franchiseId);

    void deleteByIdFranchiseId(Long franchiseId);
}