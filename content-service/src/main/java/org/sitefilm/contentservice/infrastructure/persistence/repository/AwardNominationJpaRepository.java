package org.sitefilm.contentservice.infrastructure.persistence.repository;

import org.sitefilm.contentservice.infrastructure.persistence.entity.AwardNominationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AwardNominationJpaRepository extends JpaRepository<AwardNominationEntity, Long> {

    List<AwardNominationEntity> findByContentId(Long contentId);

    List<AwardNominationEntity> findByCategoryId(Long categoryId);

    void deleteByCategoryId(Long categoryId);
}