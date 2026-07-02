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
public class Season {

    private Long id;

    private Long contentId;

    private Short seasonNumber;

    private String posterUrl;

    private LocalDate releaseDate;

    private Short episodesCount;

    @Builder.Default
    private Set<SeasonTranslation> translations = new LinkedHashSet<>();

    @Builder.Default
    private Set<Episode> episodes = new LinkedHashSet<>();

    public void replaceTranslations(Set<SeasonTranslation> replacement) {
        this.translations.clear();
        if (replacement != null) {
            this.translations.addAll(replacement);
        }
    }

    public void replaceEpisodes(Set<Episode> replacement) {
        this.episodes.clear();
        if (replacement != null) {
            this.episodes.addAll(replacement);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Season other)) return false;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return id == null ? 0 : id.hashCode();
    }
}