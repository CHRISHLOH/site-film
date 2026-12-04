package com.sitefilm.etl.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@Component
public class EtlJobRunner {
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final ExecutorService executor;

    public EtlJobRunner(ExecutorService executor) {
        this.executor = executor;
    }

    public ResponseEntity<String> startAsync(String name, Runnable job) {
        if (!running.compareAndSet(false, true)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("ETL уже выполняется");
        }
        executor.execute(() -> {
            try {
                job.run();
                log.info("ETL '{}' завершён", name);
            } catch (RuntimeException e) {
                log.error("ETL '{}' завершился ошибкой", name, e);
            } finally {
                running.set(false);
            }
        });
        return ResponseEntity.accepted().body("Запущено: " + name);
    }

    public ResponseEntity<String> runSync(String name, Runnable job) {
        if (!running.compareAndSet(false, true)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("ETL уже выполняется");
        }
        try {
            job.run();
            return ResponseEntity.ok("Отработало: " + name);
        } finally {
            running.set(false);
        }
    }
}
