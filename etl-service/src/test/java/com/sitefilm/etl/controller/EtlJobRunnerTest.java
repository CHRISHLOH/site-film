package com.sitefilm.etl.controller;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;

class EtlJobRunnerTest {

    @Test
    void secondCallWhileBusyReturns409AndLockReleasesAfterCompletion() throws Exception {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            EtlJobRunner runner = new EtlJobRunner(executor);
            CountDownLatch started = new CountDownLatch(1);
            CountDownLatch release = new CountDownLatch(1);

            ResponseEntity<String> first = runner.startAsync("long job", () -> {
                started.countDown();
                try {
                    release.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            assertThat(first.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);
            assertThat(started.await(5, TimeUnit.SECONDS)).isTrue();

            assertThat(runner.startAsync("another", () -> {}).getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
            assertThat(runner.runSync("sync", () -> {}).getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

            release.countDown();
            executor.shutdown();
            assertThat(executor.awaitTermination(5, TimeUnit.SECONDS)).isTrue();

            assertThat(runner.runSync("after completion", () -> {}).getStatusCode()).isEqualTo(HttpStatus.OK);
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void syncJobRunsInCallerThreadAndReleasesLock() {
        EtlJobRunner runner = new EtlJobRunner(Executors.newSingleThreadExecutor());
        AtomicBoolean ran = new AtomicBoolean(false);

        ResponseEntity<String> response = runner.runSync("page", () -> ran.set(true));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(ran).isTrue();
        assertThat(runner.runSync("next", () -> {}).getStatusCode()).isEqualTo(HttpStatus.OK);
    }
}
