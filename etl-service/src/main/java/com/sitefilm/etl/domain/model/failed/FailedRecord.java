package com.sitefilm.etl.domain.model.failed;

import java.time.OffsetDateTime;

public record FailedRecord(
        Integer id,
        EntityType entityType,
        Long external_id,
        Stage stage,
        String error_type,
        String error_message,
        String payload,
        OffsetDateTime createdAt
) {
    public static FailedRecord forRequest(EntityType entityType, Long externalId, RuntimeException e, String payload) {
        return new FailedRecord(null, entityType, externalId, Stage.REQUEST,
                e.getClass().getName(), e.getMessage(), payload, null);
    }
}
