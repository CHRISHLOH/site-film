package com.sitefilm.etl.infrastructure.persistense.tmdb.service;

import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

@Component
public class SavepointExecutor {
    private final TransactionTemplate nested;

    public SavepointExecutor(PlatformTransactionManager tm) {
        this.nested = new TransactionTemplate(tm);
        this.nested.setPropagationBehavior(TransactionDefinition.PROPAGATION_NESTED);
    }

    public void run(Runnable action) {
        nested.executeWithoutResult(_ -> action.run());
    }
}
