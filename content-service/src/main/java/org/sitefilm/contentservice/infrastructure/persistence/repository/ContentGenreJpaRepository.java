package org.sitefilm.contentservice.infrastructure.persistence.repository;

import org.sitefilm.contentservice.infrastructure.persistence.entity.ContentGenreEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ContentGenreJpaRepository
        extends JpaRepository<ContentGenreEntity, ContentGenreEntity.Id> {

    List<ContentGenreEntity> findByIdContentIdIn(Collection<Long> contentIds);

    List<ContentGenreEntity> findByIdContentId(Long contentId);

    void deleteByIdContentId(Long contentId);
}