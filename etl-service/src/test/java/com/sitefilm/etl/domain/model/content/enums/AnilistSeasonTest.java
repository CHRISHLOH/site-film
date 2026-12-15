package com.sitefilm.etl.domain.model.content.enums;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class AnilistSeasonTest {

    @ParameterizedTest
    @CsvSource({
            "WINTER, 1",
            "SPRING, 2",
            "SUMMER, 3",
            "FALL, 4",
            "winter, 1",
            " fall , 4"
    })
    void fromAnilist_knownSeasonMapsToId(String value, short expectedId) {
        AnilistSeason season = AnilistSeason.fromAnilist(value);

        assertThat(season).isNotNull();
        assertThat(season.getId()).isEqualTo(expectedId);
    }

    @Test
    void idsMatchAnimeDetailsReleaseSeason() {
        assertThat(AnilistSeason.WINTER.getId()).isEqualTo((short) 1);
        assertThat(AnilistSeason.SPRING.getId()).isEqualTo((short) 2);
        assertThat(AnilistSeason.SUMMER.getId()).isEqualTo((short) 3);
        assertThat(AnilistSeason.FALL.getId()).isEqualTo((short) 4);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  ", "AUTUMN", "WINTER 2024", "UNKNOWN"})
    void fromAnilist_nullOrUnknownReturnsNull(String value) {
        assertThat(AnilistSeason.fromAnilist(value)).isNull();
    }
}
