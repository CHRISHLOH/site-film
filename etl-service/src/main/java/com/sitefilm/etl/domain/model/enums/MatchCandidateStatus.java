package com.sitefilm.etl.domain.model.enums;

import lombok.Getter;

import java.util.Arrays;

/**
 * Статус кандидата на matching (content_match_candidates.status).
 */
@Getter
public enum MatchCandidateStatus {
    PENDING((short) 1),
    CONFIRMED((short) 2),
    REJECTED((short) 3);

    private final short id;

    MatchCandidateStatus(short id) {
        this.id = id;
    }

    public static MatchCandidateStatus fromId(Short value) {
        return Arrays.stream(values())
                .filter(s -> s.id == value)
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("Unknown MatchCandidateStatus id: " + value));
    }
}
