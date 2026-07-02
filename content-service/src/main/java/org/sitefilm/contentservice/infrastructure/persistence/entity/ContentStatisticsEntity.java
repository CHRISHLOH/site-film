package org.sitefilm.contentservice.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "content_statistics", schema = "content_service")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentStatisticsEntity {

    @Id
    @Column(name = "content_id", nullable = false)
    private Long contentId;

    @Column(name = "votes_count", nullable = false)
    private Long votesCount;

    @Column(name = "rating_sum", nullable = false)
    private Long ratingSum;

    @Column(name = "imdb_rating", precision = 3, scale = 1)
    private BigDecimal imdbRating;

    @Column(name = "kinopoisk_rating", precision = 3, scale = 1)
    private BigDecimal kinopoiskRating;

    @Column(name = "average_rating", nullable = false, precision = 4, scale = 2)
    private BigDecimal averageRating;

    @Column(name = "last_updated_at", nullable = false)
    private Instant lastUpdatedAt;
}