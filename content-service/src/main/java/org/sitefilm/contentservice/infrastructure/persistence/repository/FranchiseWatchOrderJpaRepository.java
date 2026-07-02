package org.sitefilm.contentservice.infrastructure.persistence.repository;

import org.sitefilm.contentservice.infrastructure.persistence.entity.FranchiseWatchOrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FranchiseWatchOrderJpaRepository
        extends JpaRepository<FranchiseWatchOrderEntity, Long> {

    List<FranchiseWatchOrderEntity> findByFranchiseId(Long franchiseId);

    void deleteByFranchiseId(Long franchiseId);
}