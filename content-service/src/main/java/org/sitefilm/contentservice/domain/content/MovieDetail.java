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
public class MovieDetail {

    private Long budget;

    private Long boxOffice;

    private Short duration;

    private LocalDate releaseDate;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        return o instanceof MovieDetail;
    }

    @Override
    public int hashCode() {
        return MovieDetail.class.hashCode();
    }
}