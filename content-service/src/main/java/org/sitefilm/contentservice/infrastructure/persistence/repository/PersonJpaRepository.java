package org.sitefilm.contentservice.infrastructure.persistence.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.sitefilm.contentservice.infrastructure.persistence.entity.PersonEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonJpaRepository extends JpaRepository<PersonEntity, Long> {

    Page<PersonEntity> findByOriginalNameContainingIgnoreCase(String search, Pageable pageable);
}