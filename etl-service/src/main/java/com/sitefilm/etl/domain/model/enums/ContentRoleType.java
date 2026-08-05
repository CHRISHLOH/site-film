package com.sitefilm.etl.domain.model.enums;

import lombok.Getter;

import java.util.Arrays;

@Getter
public enum ContentRoleType {
    CAST((short) 1, "Cast"),
    CREW((short) 2, "Crew");

    private final short id;
    private final String value;

    ContentRoleType(short id, String value) {
        this.id = id;
        this.value = value;
    }

    public static ContentRoleType fromTmdb(String role) {
        return Arrays.stream(values())
                .filter(c -> c.value.equals(role))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("Unknown TMDB department: " + role)
                );
    }

}
