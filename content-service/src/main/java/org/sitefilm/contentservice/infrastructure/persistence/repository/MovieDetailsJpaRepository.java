package org.sitefilm.contentservice.infrastructure.persistence.repository;

import org.sitefilm.contentservice.infrastructure.persistence.entity.MovieDetailsEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface MovieDetailsJpaRepository extends JpaRepository<MovieDetailsEntity, Long> {

    Optional<MovieDetailsEntity> findByContentId(Long contentId);

    List<MovieDetailsEntity> findByContentIdIn(Collection<Long> contentIds);

    void deleteByContentId(Long contentId);
}