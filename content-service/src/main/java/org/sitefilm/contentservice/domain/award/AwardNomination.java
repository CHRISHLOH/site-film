package org.sitefilm.contentservice.domain.award;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Getter
@Setter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class AwardNomination {

    private Long id;

    private Long categoryId;

    private Long contentId;

    private String workTitle;

    private Integer year;

    private Integer editionNumber;

    private Boolean isWinner;

    private LocalDate ceremonyDate;

    private String notes;

    private Instant createdAt;

    @Builder.Default
    private Set<AwardNominationTranslation> translations = new LinkedHashSet<>();

    @Builder.Default
    private Set<AwardNominationPerson> persons = new LinkedHashSet<>();

    public void replaceTranslations(Set<AwardNominationTranslation> replacement) {
        this.translations.clear();
        if (replacement != null) {
            this.translations.addAll(replacement);
        }
    }

    public void replacePersons(Set<AwardNominationPerson> replacement) {
        this.persons.clear();
        if (replacement != null) {
            this.persons.addAll(replacement);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AwardNomination other)) return false;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return id == null ? 0 : id.hashCode();
    }
}