package com.sitefilm.etl.domain.model.person;

public record PersonTranslationRow(
        Long personId,
        String locale,
        String localeName,
        String biography
) {
}