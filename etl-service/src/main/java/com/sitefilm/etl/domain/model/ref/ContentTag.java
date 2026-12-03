package com.sitefilm.etl.domain.model.ref;

public record ContentTag(
        Long contentId,
        Long tagId,
        Short rank,
        boolean isSpoiler
) {
}
