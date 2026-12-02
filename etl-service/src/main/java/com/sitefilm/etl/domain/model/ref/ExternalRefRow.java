package com.sitefilm.etl.domain.model.ref;

public record ExternalRefRow(
        short source,
        short kind,
        long externalId,
        short entityType,
        long entityId
) {
}
