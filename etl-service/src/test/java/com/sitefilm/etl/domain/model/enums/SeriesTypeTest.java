package com.sitefilm.etl.domain.model.enums;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class SeriesTypeTest {

    @ParameterizedTest
    @CsvSource({
            "Documentary, DOCUMENTARY",
            "News, NEWS",
            "Miniseries, MINISERIES",
            "Reality, REALITY",
            "Scripted, SCRIPTED",
            "Talk Show, TALK_SHOW",
            "Video, VIDEO",
            "Unknown, UNKNOWN"
    })
    void toDb_known(String type, SeriesType expected) {
        assertThat(SeriesType.toDb(type)).isEqualTo(expected);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  ", "Animation", "Variety"})
    void toDb_unknownOrDefaultsToUnknown(String type) {
        assertThat(SeriesType.toDb(type)).isEqualTo(SeriesType.UNKNOWN);
    }

    @ParameterizedTest
    @CsvSource({
            "DOCUMENTARY, 1",
            "NEWS, 2",
            "MINISERIES, 3",
            "REALITY, 4",
            "SCRIPTED, 5",
            "TALK_SHOW, 6",
            "VIDEO, 7",
            "UNKNOWN, 8"
    })
    void idValues(SeriesType type, short expectedId) {
        assertThat(type.getId()).isEqualTo(expectedId);
    }
}
