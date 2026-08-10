package com.sitefilm.etl.domain.model.content.enums;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class ContentStatusTest {

    @ParameterizedTest
    @CsvSource({
            "Rumored, RUMORED",
            "Planned, PLANNED",
            "In Production, IN_PRODUCTION",
            "Post Production, POST_PRODUCTION",
            "Released, RELEASED",
            "Canceled, CANCELED",
            "Returning Series, RETURNING_SERIES",
            "Ended, ENDED",
            "Pilot, PILOT",
            "Unknown, UNKNOWN"
    })
    void getByStatusName_known(String name, ContentStatus expected) {
        assertThat(ContentStatus.getByStatusName(name)).isEqualTo(expected);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  ", "Some_Future_Status"})
    void getByStatusName_unknownOrDefaultsToUnknown(String name) {
        assertThat(ContentStatus.getByStatusName(name)).isEqualTo(ContentStatus.UNKNOWN);
    }

    @Test
    void everyValueHasNonNullId() {
        for (ContentStatus s : ContentStatus.values()) {
            assertThat(s.getId()).isNotNull();
        }
    }

    @Test
    void everyValueHasNonBlankStatus() {
        for (ContentStatus s : ContentStatus.values()) {
            assertThat(s.getStatus()).isNotBlank();
        }
    }
}
