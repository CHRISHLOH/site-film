package org.sitefilm.contentservice.infrastructure.persistence.repository;

import org.sitefilm.contentservice.infrastructure.persistence.entity.AwardNominationPersonEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface AwardNominationPersonJpaRepository
        extends JpaRepository<AwardNominationPersonEntity, AwardNominationPersonEntity.Id> {

    List<AwardNominationPersonEntity> findByIdNominationIdIn(Collection<Long> nominationIds);

    void deleteByIdNominationId(Long nominationId);
}