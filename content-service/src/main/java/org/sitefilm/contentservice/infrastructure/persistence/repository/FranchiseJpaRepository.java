package org.sitefilm.contentservice.infrastructure.persistence.repository;

import org.sitefilm.contentservice.infrastructure.persistence.entity.FranchiseEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FranchiseJpaRepository extends JpaRepository<FranchiseEntity, Long> {

    Optional<FranchiseEntity> findByCode(String code);
}