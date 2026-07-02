package org.sitefilm.contentservice.domain.enums;

import lombok.Getter;

@Getter
public enum Gender {
    MALE((short) 0),
    FEMALE((short) 1),
    OTHER((short) 2);

    private final short value;

    Gender(short value) {
        this.value = value;
    }

    public static Gender fromValue(short value) {
        for (Gender gender : values()) {
            if (gender.value == value) return gender;
        }
        throw new IllegalArgumentException("Unknown Gender value: " + value);
    }
}
