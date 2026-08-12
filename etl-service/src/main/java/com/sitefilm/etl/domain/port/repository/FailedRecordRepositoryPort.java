package com.sitefilm.etl.domain.port.repository;

import com.sitefilm.etl.domain.model.failed.FailedRecord;

public interface FailedRecordRepositoryPort {
    void saveFailedRecord(FailedRecord failedRecord);
}