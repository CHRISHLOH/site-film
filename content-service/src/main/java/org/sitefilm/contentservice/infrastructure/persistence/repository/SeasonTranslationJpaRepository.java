package org.sitefilm.contentservice.infrastructure.persistence.repository;

import org.sitefilm.contentservice.infrastructure.persistence.entity.SeasonTranslationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface SeasonTranslationJpaRepository
        extends JpaRepository<SeasonTranslationEntity, SeasonTranslationEntity.Id> {

    List<SeasonTranslationEntity> findByIdSeasonIdIn(Collection<Long> seasonIds);

    List<SeasonTranslationEntity> findByIdSeasonId(Long seasonId);

    void deleteByIdSeasonId(Long seasonId);
}