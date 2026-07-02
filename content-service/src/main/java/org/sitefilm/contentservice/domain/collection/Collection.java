package org.sitefilm.contentservice.domain.collection;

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
public class Collection {

    private Long id;

    private String code;

    private String posterUrl;

    private Short displayOrder;

    private Long externalId;

    private Short source;

    private Instant createdAt;

    private Instant updatedAt;

    @Builder.Default
    private Set<CollectionTranslation> translations = new LinkedHashSet<>();

    @Builder.Default
    private Set<CollectionItem> items = new LinkedHashSet<>();

    public void replaceTranslations(Set<CollectionTranslation> replacement) {
        this.translations.clear();
        if (replacement != null) {
            this.translations.addAll(replacement);
        }
    }

    public void replaceItems(Set<CollectionItem> replacement) {
        this.items.clear();
        if (replacement != null) {
            this.items.addAll(replacement);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Collection other)) return false;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return id == null ? 0 : id.hashCode();
    }
}