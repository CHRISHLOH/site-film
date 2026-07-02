package org.sitefilm.contentservice.infrastructure.persistence.repository;

import org.sitefilm.contentservice.infrastructure.persistence.entity.PersonTranslationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface PersonTranslationJpaRepository
        extends JpaRepository<PersonTranslationEntity, PersonTranslationEntity.Id> {

    List<PersonTranslationEntity> findByIdPersonIdIn(Collection<Long> personIds);

    List<PersonTranslationEntity> findByIdPersonId(Long personId);

    void deleteByIdPersonId(Long personId);
}