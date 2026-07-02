package org.sitefilm.contentservice.domain.relation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.Objects;

@Getter
@Setter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class ContentPerson {

    private Long contentId;

    private Long personId;

    private Long careerId;

    private String characterName;

    private Short displayOrderInContent;

    private Instant createdAt;

    private Instant updatedAt;

    public boolean isSameIdentity(ContentPerson other) {
        return Objects.equals(contentId, other.contentId)
                && Objects.equals(personId, other.personId)
                && Objects.equals(careerId, other.careerId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ContentPerson other)) return false;
        return Objects.equals(contentId, other.contentId)
                && Objects.equals(personId, other.personId)
                && Objects.equals(careerId, other.careerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(contentId, personId, careerId);
    }
}