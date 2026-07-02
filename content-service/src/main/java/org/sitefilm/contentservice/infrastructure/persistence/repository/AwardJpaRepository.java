package org.sitefilm.contentservice.infrastructure.persistence.repository;

import org.sitefilm.contentservice.infrastructure.persistence.entity.AwardEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AwardJpaRepository extends JpaRepository<AwardEntity, Long> {
}