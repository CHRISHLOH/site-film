package org.sitefilm.contentservice.infrastructure.persistence.repository;

import org.sitefilm.contentservice.infrastructure.persistence.entity.ContentStatisticsEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ContentStatisticsJpaRepository
        extends JpaRepository<ContentStatisticsEntity, Long> {

    List<ContentStatisticsEntity> findByContentIdIn(Collection<Long> contentIds);

    Optional<ContentStatisticsEntity> findByContentId(Long contentId);
}