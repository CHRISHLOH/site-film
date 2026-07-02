package org.sitefilm.contentservice.infrastructure.persistence.repository;

import org.sitefilm.contentservice.infrastructure.persistence.entity.AwardNominationTranslationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface AwardNominationTranslationJpaRepository
        extends JpaRepository<AwardNominationTranslationEntity, AwardNominationTranslationEntity.Id> {

    List<AwardNominationTranslationEntity> findByIdNominationIdIn(Collection<Long> nominationIds);

    void deleteByIdNominationId(Long nominationId);
}