package org.sitefilm.contentservice.infrastructure.persistence.repository;

import org.sitefilm.contentservice.infrastructure.persistence.entity.FranchiseWatchOrderItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface FranchiseWatchOrderItemJpaRepository
        extends JpaRepository<FranchiseWatchOrderItemEntity, FranchiseWatchOrderItemEntity.Id> {

    List<FranchiseWatchOrderItemEntity> findByIdWatchOrderIdIn(Collection<Long> watchOrderIds);

    void deleteByIdWatchOrderId(Long watchOrderId);
}