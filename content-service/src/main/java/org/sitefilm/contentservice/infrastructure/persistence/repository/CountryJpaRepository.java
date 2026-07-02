package org.sitefilm.contentservice.infrastructure.persistence.repository;

import org.sitefilm.contentservice.infrastructure.persistence.entity.CountryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;

public interface CountryJpaRepository extends JpaRepository<CountryEntity, Long> {

    long countByIdIn(Collection<Long> ids);
}