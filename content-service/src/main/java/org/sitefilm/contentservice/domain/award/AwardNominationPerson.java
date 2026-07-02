package org.sitefilm.contentservice.domain.award;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

@Getter
@Setter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class AwardNominationPerson {

    private Long personId;

    private Long careerId;

    private Integer displayOrder;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AwardNominationPerson other)) return false;
        return Objects.equals(personId, other.personId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(personId);
    }
}