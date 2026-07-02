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
@Table(name = "franchise_watch_order_items", schema = "content_service")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FranchiseWatchOrderItemEntity {

    @EmbeddedId
    private Id id;

    @Column(name = "position", nullable = false)
    private Integer position;

    @Column(name = "is_optional")
    private Boolean isOptional;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Embeddable
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Id implements Serializable {
        @Column(name = "watch_order_id")
        private Long watchOrderId;

        @Column(name = "content_id")
        private Long contentId;

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Id other)) return false;
            return Objects.equals(watchOrderId, other.watchOrderId) && Objects.equals(contentId, other.contentId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(watchOrderId, contentId);
        }
    }
}