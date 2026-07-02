package org.sitefilm.contentservice.domain.franchise;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Getter
@Setter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class WatchOrder {

    private Long id;

    private Long franchiseId;

    private String code;

    private String name;

    private String description;

    @Builder.Default
    private Set<WatchOrderItem> items = new LinkedHashSet<>();

    public void replaceItems(Set<WatchOrderItem> replacement) {
        this.items.clear();
        if (replacement != null) {
            this.items.addAll(replacement);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WatchOrder other)) return false;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return id == null ? 0 : id.hashCode();
    }
}