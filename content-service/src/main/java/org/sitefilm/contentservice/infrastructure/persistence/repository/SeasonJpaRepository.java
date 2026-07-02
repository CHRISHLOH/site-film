package org.sitefilm.contentservice.infrastructure.persistence.repository;

import org.sitefilm.contentservice.infrastructure.persistence.entity.SeasonEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeasonJpaRepository extends JpaRepository<SeasonEntity, Long> {

    List<SeasonEntity> findByContentId(Long contentId);
}