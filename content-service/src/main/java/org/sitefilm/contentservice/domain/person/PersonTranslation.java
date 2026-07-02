package org.sitefilm.contentservice.domain.person;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

@Getter
@Setter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class PersonTranslation {

    private String locale;

    private String localeName;

    private String biography;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PersonTranslation other)) return false;
        return Objects.equals(locale, other.locale);
    }

    @Override
    public int hashCode() {
        return Objects.hash(locale);
    }
}