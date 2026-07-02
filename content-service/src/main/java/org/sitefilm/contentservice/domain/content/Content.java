package org.sitefilm.contentservice.domain.content;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.sitefilm.contentservice.domain.enums.ContentStatus;
import org.sitefilm.contentservice.domain.enums.ContentType;
import org.sitefilm.contentservice.domain.enums.Source;

@Getter
@Setter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class Content {

    private Long id;

    private String originalTitle;

    private ContentType contentType;

    private String posterUrl;

    private ContentStatus status;

    private String ageRating;

    private Long externalId;

    private Source source;

    private Instant createdAt;

    private Instant updatedAt;

    @Builder.Default
    private Set<ContentTranslation> translations = new LinkedHashSet<>();

    private MovieDetail movieDetail;

    private SeriesDetail seriesDetail;

    @Builder.Default
    private Set<Long> genreIds = new LinkedHashSet<>();

    @Builder.Default
    private Set<Long> countryIds = new LinkedHashSet<>();

    public Optional<MovieDetail> movieDetail() {
        return Optional.ofNullable(movieDetail);
    }

    public Optional<SeriesDetail> seriesDetail() {
        return Optional.ofNullable(seriesDetail);
    }

    public void replaceTranslations(Set<ContentTranslation> replacement) {
        this.translations.clear();
        if (replacement != null) {
            this.translations.addAll(replacement);
        }
    }

    public void replaceGenreIds(Set<Long> replacement) {
        this.genreIds.clear();
        if (replacement != null) {
            this.genreIds.addAll(replacement);
        }
    }

    public void replaceCountryIds(Set<Long> replacement) {
        this.countryIds.clear();
        if (replacement != null) {
            this.countryIds.addAll(replacement);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Content other)) return false;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return id == null ? 0 : id.hashCode();
    }
}