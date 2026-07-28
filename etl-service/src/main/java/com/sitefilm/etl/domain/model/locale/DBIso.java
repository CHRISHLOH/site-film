package com.sitefilm.etl.domain.model.locale;

import lombok.Getter;

@Getter
public enum DBIso {
    ISO_RU("ru-RU"),
    ISO_EN("en-US"),
    ISO_DE("de-DE"),
    ISO_ES("es-ES"),
    ISO_FR("fr-FR"),
    ISO_JP("ja-JP");

    private final String code;

    DBIso(String code) {
        this.code = code;
    }
}
