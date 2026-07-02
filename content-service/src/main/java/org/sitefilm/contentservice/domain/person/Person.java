package org.sitefilm.contentservice.domain.person;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.sitefilm.contentservice.domain.enums.Gender;
import org.sitefilm.contentservice.domain.enums.Source;

@Getter
@Setter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class Person {

    private Long id;

    private String originalName;

    private LocalDate birthDate;

    private LocalDate deathDate;

    private Gender gender;

    private String birthPlace;

    private Short knownAs;

    private String photoUrl;

    private Long externalId;

    private Source source;

    private Instant createdAt;

    private Instant updatedAt;

    @Builder.Default
    private Set<PersonTranslation> translations = new LinkedHashSet<>();

    public Optional<PersonTranslation> translation(String locale) {
        if (translations == null) return Optional.empty();
        return translations.stream().filter(t -> t.getLocale().equals(locale)).findFirst();
    }

    public void replaceTranslations(Set<PersonTranslation> replacement) {
        this.translations.clear();
        if (replacement != null) {
            this.translations.addAll(replacement);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Person other)) return false;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return id == null ? 0 : id.hashCode();
    }
}