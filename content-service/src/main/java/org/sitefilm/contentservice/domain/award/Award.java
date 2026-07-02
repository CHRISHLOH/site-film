package org.sitefilm.contentservice.domain.award;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@Getter
@Setter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class Award {

    private Long id;

    private String machineName;

    private String logoUrl;

    private Long countryId;

    private Integer foundedYear;

    private Map<String, String> translations;

    private Instant createdAt;

    @Builder.Default
    private Set<AwardCategory> categories = new LinkedHashSet<>();

    public void replaceCategories(Set<AwardCategory> replacement) {
        this.categories.clear();
        if (replacement != null) {
            this.categories.addAll(replacement);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Award other)) return false;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return id == null ? 0 : id.hashCode();
    }
}