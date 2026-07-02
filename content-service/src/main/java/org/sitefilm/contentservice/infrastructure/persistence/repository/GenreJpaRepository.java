package org.sitefilm.contentservice.infrastructure.persistence.repository;

import org.sitefilm.contentservice.infrastructure.persistence.entity.GenreEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;

public interface GenreJpaRepository extends JpaRepository<GenreEntity, Long> {

    long countByIdIn(Collection<Long> ids);
}