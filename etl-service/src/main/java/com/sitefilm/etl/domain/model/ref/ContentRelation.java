package com.sitefilm.etl.domain.model.ref;

public record ContentRelation(
        Long fromContentId,
        Long toContentId,
        Short relationTypeId,
        Short source
) {
}
