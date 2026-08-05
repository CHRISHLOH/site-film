package com.sitefilm.etl.domain.model.enums;

import lombok.Getter;
import java.util.stream.Stream;

@Getter
public enum SeriesType {
    DOCUMENTARY((short) 1, "Documentary"),
    NEWS((short) 2,"News"),
    MINISERIES((short) 3,"Miniseries"),
    REALITY((short) 4,"Reality"),
    SCRIPTED((short) 5,"Scripted"),
    TALK_SHOW((short) 6,"Talk Show"),
    VIDEO((short) 7,"Video"),
    UNKNOWN((short) 8, "Unknown");

    private final short id;
    private final String type;

    SeriesType(short id, String type) {
        this.id = id;
        this.type = type;
    }

    public static SeriesType toDb(String type) {
        if(type == null) {
            return UNKNOWN;
        }
        return Stream.of(SeriesType.values())
                .filter(seriesType -> seriesType.getType().equals(type))
                .findFirst()
                .orElse(UNKNOWN);
    }
}
