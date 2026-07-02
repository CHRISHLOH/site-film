package org.sitefilm.contentservice.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "award_nomination_persons", schema = "content_service")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AwardNominationPersonEntity {

    @EmbeddedId
    private Id id;

    @Column(name = "career_id")
    private Long careerId;

    @Column(name = "display_order")
    private Integer displayOrder;

    @Embeddable
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Id implements Serializable {
        @Column(name = "nomination_id")
        private Long nominationId;

        @Column(name = "person_id")
        private Long personId;

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Id other)) return false;
            return Objects.equals(nominationId, other.nominationId) && Objects.equals(personId, other.personId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(nominationId, personId);
        }
    }
}