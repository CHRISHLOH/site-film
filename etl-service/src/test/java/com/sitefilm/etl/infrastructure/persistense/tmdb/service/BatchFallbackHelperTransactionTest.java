package com.sitefilm.etl.infrastructure.persistense.tmdb.service;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
class BatchFallbackHelperTransactionTest {

    @Container
    private static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:17-alpine");

    private static AnnotationConfigApplicationContext context;
    private static JdbcTemplate jdbc;
    private static TransactionTemplate outer;
    private static TransactionTemplate nested;
    private static BatchFallbackHelper helper;

    @BeforeAll
    static void setUp() {
        context = new AnnotationConfigApplicationContext(Config.class);
        jdbc = context.getBean(JdbcTemplate.class);
        PlatformTransactionManager tm = context.getBean(PlatformTransactionManager.class);
        outer = new TransactionTemplate(tm);
        nested = new TransactionTemplate(tm);
        nested.setPropagationBehavior(TransactionDefinition.PROPAGATION_NESTED);
        helper = context.getBean(BatchFallbackHelper.class);
        jdbc.execute("create table parent(id int primary key)");
        jdbc.execute("create table child(id int primary key, parent_id int not null references parent(id))");
        jdbc.update("insert into parent(id) values (1)");
    }

    @AfterAll
    static void tearDown() {
        if (context != null) {
            context.close();
        }
    }

    @Test
    void batchFailureFallsBackToSingleSavesAndOuterCommits() {
        List<int[]> items = List.of(new int[]{1, 1}, new int[]{2, 999}, new int[]{3, 1});
        List<Integer> failed = new ArrayList<>();

        outer.executeWithoutResult(_ -> helper.saveBatchWithFallback(
                items,
                batch -> jdbc.batchUpdate(
                        "insert into child(id, parent_id) values (?, ?)",
                        batch, batch.size(),
                        (ps, row) -> {
                            ps.setInt(1, row[0]);
                            ps.setInt(2, row[1]);
                        }),
                row -> {
                    try {
                        nested.executeWithoutResult(_ ->
                                jdbc.update("insert into child(id, parent_id) values (?, ?)", row[0], row[1]));
                    } catch (DataAccessException e) {
                        failed.add(row[0]);
                    }
                }));

        assertThat(failed).containsExactly(2);
        assertThat(jdbc.queryForList("select id from child order by id", Integer.class))
                .containsExactly(1, 3);
    }

    @Configuration
    @EnableTransactionManagement
    static class Config {
        @Bean
        DataSource dataSource() {
            DriverManagerDataSource ds = new DriverManagerDataSource(
                    POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
            ds.setDriverClassName(POSTGRES.getDriverClassName());
            return ds;
        }

        @Bean
        PlatformTransactionManager transactionManager(DataSource dataSource) {
            return new DataSourceTransactionManager(dataSource);
        }

        @Bean
        JdbcTemplate jdbcTemplate(DataSource dataSource) {
            return new JdbcTemplate(dataSource);
        }

        @Bean
        BatchFallbackHelper batchFallbackHelper(PlatformTransactionManager tm) {
            return new BatchFallbackHelper(new SavepointExecutor(tm));
        }
    }
}
