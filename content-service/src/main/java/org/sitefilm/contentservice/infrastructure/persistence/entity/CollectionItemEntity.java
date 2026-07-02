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
@Table(name = "collection_items", schema = "content_service")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CollectionItemEntity {

    @EmbeddedId
    private Id id;

    @Column(name = "display_order", nullable = false)
    private Short displayOrder;

    @Column(name = "added_at", nullable = false)
    private Instant addedAt;

    @Embeddable
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Id implements Serializable {
        @Column(name = "collection_id")
        private Long collectionId;

        @Column(name = "content_id")
        private Long contentId;

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Id other)) return false;
            return Objects.equals(collectionId, other.collectionId) && Objects.equals(contentId, other.contentId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(collectionId, contentId);
        }
    }
}