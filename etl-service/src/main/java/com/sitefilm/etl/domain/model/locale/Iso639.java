package com.sitefilm.etl.domain.model.locale;

import lombok.Getter;

@Getter
public enum Iso639 {
    ISO_639_1_EN("en"),
    ISO_639_1_RU("ru"),
    ISO_639_1_FR("fr"),
    ISO_639_1_DE("de"),
    ISO_639_1_ES("es"),
    ISO_639_1_JP("ja");

    private final String code;

    Iso639(String code) {
        this.code = code;
    }
}
