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
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "content_persons", schema = "content_service")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentPersonEntity {

    @EmbeddedId
    private Id id;

    @Column(name = "character_name")
    private String characterName;

    @Column(name = "display_order_in_content")
    private Short displayOrderInContent;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Embeddable
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Id implements Serializable {
        @Column(name = "content_id")
        private Long contentId;

        @Column(name = "person_id")
        private Long personId;

        @Column(name = "career_id")
        private Long careerId;

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Id other)) return false;
            return Objects.equals(contentId, other.contentId)
                    && Objects.equals(personId, other.personId)
                    && Objects.equals(careerId, other.careerId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(contentId, personId, careerId);
        }
    }
}