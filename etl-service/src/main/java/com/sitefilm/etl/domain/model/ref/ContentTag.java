package com.sitefilm.etl.domain.model.ref;

public record ContentTag(
        Short tagId,
        Short rank,
        Boolean isSpoiler
) {
}
