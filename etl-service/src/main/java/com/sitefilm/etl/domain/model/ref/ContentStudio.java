package com.sitefilm.etl.domain.model.ref;

public record ContentStudio(
        Long contentId,
        Long studioId,
        boolean isMain
) {
}
