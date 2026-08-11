package com.sitefilm.etl.infrastructure.persistense.tmdb.service;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.function.Consumer;

@Component
public class BatchFallbackHelper {

    @Transactional(propagation = Propagation.NESTED)
    public <T> void saveBatchWithFallback(List<T> items,
                                          Consumer<List<T>> batchOp,
                                          Consumer<T> singleOp) {
        if (items.isEmpty()) return;
        try {
            batchOp.accept(items);
        } catch (DataIntegrityViolationException e) {
            items.forEach(singleOp);
        }
    }
}