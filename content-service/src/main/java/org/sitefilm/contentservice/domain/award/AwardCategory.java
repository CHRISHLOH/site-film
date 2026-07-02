package org.sitefilm.contentservice.domain.award;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;
import java.util.Objects;

@Getter
@Setter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class AwardCategory {

    private Long id;

    private Long awardId;

    private String machineName;

    private Map<String, String> translations;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AwardCategory other)) return false;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return id == null ? 0 : id.hashCode();
    }
}