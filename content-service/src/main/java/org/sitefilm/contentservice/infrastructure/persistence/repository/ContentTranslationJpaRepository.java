package org.sitefilm.contentservice.infrastructure.persistence.repository;

import org.sitefilm.contentservice.infrastructure.persistence.entity.ContentTranslationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ContentTranslationJpaRepository
        extends JpaRepository<ContentTranslationEntity, ContentTranslationEntity.Id> {

    List<ContentTranslationEntity> findByIdContentIdInAndIdLocale(Collection<Long> contentIds, String locale);

    Optional<ContentTranslationEntity> findByIdContentIdAndIdLocale(Long contentId, String locale);

    List<ContentTranslationEntity> findByIdContentId(Long contentId);

    void deleteByIdContentId(Long contentId);
}