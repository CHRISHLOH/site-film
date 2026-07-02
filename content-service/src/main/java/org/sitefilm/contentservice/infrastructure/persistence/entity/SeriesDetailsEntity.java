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

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "series_details", schema = "content_service")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeriesDetailsEntity {

    @Id
    @Column(name = "content_id", nullable = false)
    private Long contentId;

    @Column(name = "first_air_date")
    private LocalDate firstAirDate;

    @Column(name = "total_seasons")
    private Short totalSeasons;

    @Column(name = "total_episodes")
    private Short totalEpisodes;

    @Column(name = "average_episode_duration")
    private Short averageEpisodeDuration;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "series_status")
    private Short seriesStatus;

    @Column(name = "series_type")
    private Short seriesType;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;
}