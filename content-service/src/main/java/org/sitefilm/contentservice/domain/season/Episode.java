package org.sitefilm.contentservice.domain.season;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Getter
@Setter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class Episode {

    private Long id;

    private Long seasonId;

    private Integer episodeNumber;

    private Integer durationMinutes;

    private LocalDate airDate;

    @Builder.Default
    private Set<EpisodeTranslation> translations = new LinkedHashSet<>();

    public void replaceTranslations(Set<EpisodeTranslation> replacement) {
        this.translations.clear();
        if (replacement != null) {
            this.translations.addAll(replacement);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Episode other)) return false;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return id == null ? 0 : id.hashCode();
    }
}