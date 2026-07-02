package org.sitefilm.contentservice.infrastructure.persistence.repository;

import org.sitefilm.contentservice.infrastructure.persistence.entity.EpisodeTranslationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface EpisodeTranslationJpaRepository
        extends JpaRepository<EpisodeTranslationEntity, EpisodeTranslationEntity.Id> {

    List<EpisodeTranslationEntity> findByIdEpisodeIdIn(Collection<Long> episodeIds);

    void deleteByIdEpisodeId(Long episodeId);
}