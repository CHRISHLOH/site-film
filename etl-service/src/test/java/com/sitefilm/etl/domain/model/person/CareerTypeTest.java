package com.sitefilm.etl.domain.model.person;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CareerTypeTest {

    @ParameterizedTest
    @CsvSource({
            "Production, PRODUCTION",
            "Costume & Make-Up, COSTUME_AND_MAKE_UP",
            "Lighting, LIGHTING",
            "Actors, ACTORS",
            "Crew, CREW",
            "Directing, DIRECTING",
            "Writing, WRITING",
            "Editing, EDITING",
            "Sound, SOUND",
            "Visual Effects, VISUAL_EFFECTS",
            "Camera, CAMERA",
            "Art, ART"
    })
    void fromTmdb_knownDepartments(String tmdbName, CareerType expected) {
        assertThat(CareerType.fromTmdb(tmdbName)).isEqualTo(expected);
    }

    @Test
    void fromTmdb_nullReturnsUnknown() {
        assertThat(CareerType.fromTmdb(null)).isEqualTo(CareerType.UNKNOWN);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "  ", "unknown_department", "Costume&MakeUp"})
    void fromTmdb_unknownReturnsUnknown(String department) {
        assertThat(CareerType.fromTmdb(department)).isEqualTo(CareerType.UNKNOWN);
    }

    @ParameterizedTest
    @CsvSource({
            "1, PRODUCTION",
            "2, COSTUME_AND_MAKE_UP",
            "3, LIGHTING",
            "4, ACTORS",
            "5, CREW",
            "6, DIRECTING",
            "7, WRITING",
            "8, EDITING",
            "9, SOUND",
            "10, VISUAL_EFFECTS",
            "11, CAMERA",
            "12, ART",
            "13, UNKNOWN"
    })
    void fromId(short id, CareerType expected) {
        assertThat(CareerType.fromId(id)).isEqualTo(expected);
    }

    @Test
    void fromId_unknownValueThrows() {
        assertThatThrownBy(() -> CareerType.fromId((short) 99))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unknown CareerType id");
    }

    @Test
    void everyValueHasNonNullId() {
        for (CareerType t : CareerType.values()) {
            assertThat(t.getId()).isNotNull();
        }
    }

    @Test
    void everyValueHasNonBlankValue() {
        for (CareerType t : CareerType.values()) {
            assertThat(t.getValue()).isNotBlank();
        }
    }
}
