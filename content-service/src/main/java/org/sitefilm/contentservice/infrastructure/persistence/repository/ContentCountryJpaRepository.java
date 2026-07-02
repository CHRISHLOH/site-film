package org.sitefilm.contentservice.infrastructure.persistence.repository;

import org.sitefilm.contentservice.infrastructure.persistence.entity.ContentCountryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ContentCountryJpaRepository
        extends JpaRepository<ContentCountryEntity, ContentCountryEntity.Id> {

    List<ContentCountryEntity> findByIdContentId(Long contentId);

    void deleteByIdContentId(Long contentId);
}