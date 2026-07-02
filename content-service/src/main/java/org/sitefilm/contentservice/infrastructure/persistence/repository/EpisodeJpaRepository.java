package org.sitefilm.contentservice.infrastructure.persistence.repository;

import org.sitefilm.contentservice.infrastructure.persistence.entity.EpisodeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EpisodeJpaRepository extends JpaRepository<EpisodeEntity, Long> {

    List<EpisodeEntity> findBySeasonId(Long seasonId);

    void deleteBySeasonId(Long seasonId);
}