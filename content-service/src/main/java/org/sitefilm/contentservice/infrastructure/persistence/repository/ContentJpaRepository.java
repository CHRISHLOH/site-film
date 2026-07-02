package org.sitefilm.contentservice.infrastructure.persistence.repository;

import org.sitefilm.contentservice.domain.enums.ContentType;
import org.sitefilm.contentservice.infrastructure.persistence.entity.ContentEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ContentJpaRepository extends JpaRepository<ContentEntity, Long> {

    Page<ContentEntity> findByContentType(ContentType contentType, Pageable pageable);

    Page<ContentEntity> findByOriginalTitleContainingIgnoreCaseAndContentType(
            String title, ContentType contentType, Pageable pageable);

    @Query("""
            select distinct c from ContentEntity c
            where c.contentType = :contentType
            and (:genreId is null or c.id in (
                select g.id.contentId from ContentGenreEntity g where g.id.genreId = :genreId))
            and (:countryId is null or c.id in (
                select co.id.contentId from ContentCountryEntity co where co.id.countryId = :countryId))
            """)
    Page<ContentEntity> findMoviesWithFilters(
            @Param("contentType") ContentType contentType,
            @Param("genreId") Long genreId,
            @Param("countryId") Long countryId,
            Pageable pageable);
}