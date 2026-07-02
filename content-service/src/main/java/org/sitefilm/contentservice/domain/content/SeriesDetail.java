package org.sitefilm.contentservice.domain.content;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class SeriesDetail {

    private LocalDate firstAirDate;

    private Integer totalSeasons;

    private Integer totalEpisodes;

    private Short averageEpisodeDuration;

    private LocalDate endDate;

    private Short seriesStatus;

    private Short seriesType;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        return o instanceof SeriesDetail;
    }

    @Override
    public int hashCode() {
        return SeriesDetail.class.hashCode();
    }
}