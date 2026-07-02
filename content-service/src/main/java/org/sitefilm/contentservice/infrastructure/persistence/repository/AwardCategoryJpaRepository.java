package org.sitefilm.contentservice.infrastructure.persistence.repository;

import org.sitefilm.contentservice.infrastructure.persistence.entity.AwardCategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AwardCategoryJpaRepository extends JpaRepository<AwardCategoryEntity, Long> {

    List<AwardCategoryEntity> findByAwardId(Long awardId);

    void deleteByAwardId(Long awardId);
}