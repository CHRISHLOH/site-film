package com.sitefilm.etl.infrastructure.persistense.tmdb.fail;

import com.sitefilm.etl.domain.model.failed.FailedRecord;
import com.sitefilm.etl.domain.port.repository.FailedRecordRepositoryPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.function.Supplier;

@Slf4j
@Component
public class FailedRecordRecorder {
    private final FailedRecordRepositoryPort repository;
    private final TransactionTemplate requiresNew;

    public FailedRecordRecorder(FailedRecordRepositoryPort repository, PlatformTransactionManager tm) {
        this.repository = repository;
        this.requiresNew = new TransactionTemplate(tm);
        this.requiresNew.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    public void record(Supplier<FailedRecord> factory) {
        try {
            FailedRecord fr = factory.get();
            requiresNew.executeWithoutResult(_ -> repository.saveFailedRecord(fr));
        } catch (RuntimeException ex) {
            log.error("Не удалось сохранить failed-record", ex);
        }
    }
}
