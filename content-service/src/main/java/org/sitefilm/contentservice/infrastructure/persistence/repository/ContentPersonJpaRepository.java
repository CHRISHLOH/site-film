package org.sitefilm.contentservice.infrastructure.persistence.repository;

import org.sitefilm.contentservice.infrastructure.persistence.entity.ContentPersonEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ContentPersonJpaRepository
        extends JpaRepository<ContentPersonEntity, ContentPersonEntity.Id> {

    List<ContentPersonEntity> findByIdPersonIdIn(Collection<Long> personIds);

    List<ContentPersonEntity> findByIdPersonId(Long personId);

    List<ContentPersonEntity> findByIdContentId(Long contentId);

    List<ContentPersonEntity> findByIdContentIdAndIdCareerId(Long contentId, Long careerId);

    void deleteByIdContentId(Long contentId);

    default long deleteByIdContentIdAndIdPersonIdAndIdCareerId(Long contentId, Long personId, Long careerId) {
        var id = ContentPersonEntity.Id.builder()
                .contentId(contentId).personId(personId).careerId(careerId).build();
        if (existsById(id)) {
            deleteById(id);
            return 1L;
        }
        return 0L;
    }
}