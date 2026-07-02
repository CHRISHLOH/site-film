package org.sitefilm.contentservice.domain.franchise;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Getter
@Setter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class Franchise {

    private Long id;

    private String code;

    private Long parentFranchiseId;

    private Short sortOrder;

    private String posterUrl;

    private Integer depth;

    private Long externalId;

    private String source;

    private Instant createdAt;

    private Instant updatedAt;

    @Builder.Default
    private Set<FranchiseTranslation> translations = new LinkedHashSet<>();

    @Builder.Default
    private Set<WatchOrder> watchOrders = new LinkedHashSet<>();

    public void replaceTranslations(Set<FranchiseTranslation> replacement) {
        this.translations.clear();
        if (replacement != null) {
            this.translations.addAll(replacement);
        }
    }

    public void replaceWatchOrders(Set<WatchOrder> replacement) {
        this.watchOrders.clear();
        if (replacement != null) {
            this.watchOrders.addAll(replacement);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Franchise other)) return false;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return id == null ? 0 : id.hashCode();
    }
}