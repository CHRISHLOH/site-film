package org.sitefilm.contentservice.infrastructure.persistence.repository;

import org.sitefilm.contentservice.infrastructure.persistence.entity.SeriesDetailsEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SeriesDetailsJpaRepository extends JpaRepository<SeriesDetailsEntity, Long> {

    Optional<SeriesDetailsEntity> findByContentId(Long contentId);

    void deleteByContentId(Long contentId);
}