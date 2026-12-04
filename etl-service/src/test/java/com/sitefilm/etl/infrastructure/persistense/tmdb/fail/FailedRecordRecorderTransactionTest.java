package com.sitefilm.etl.infrastructure.persistense.tmdb.fail;

import com.sitefilm.etl.domain.model.failed.EntityType;
import com.sitefilm.etl.domain.model.failed.FailedRecord;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import javax.sql.DataSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Testcontainers
class FailedRecordRecorderTransactionTest {

    @Container
    private static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:17-alpine");

    private static AnnotationConfigApplicationContext context;
    private static JdbcTemplate jdbc;
    private static TransactionTemplate outer;
    private static FailedRecordRecorder recorder;

    @BeforeAll
    static void setUp() {
        context = new AnnotationConfigApplicationContext(Config.class);
        jdbc = context.getBean(JdbcTemplate.class);
        outer = new TransactionTemplate(context.getBean(PlatformTransactionManager.class));
        recorder = context.getBean(FailedRecordRecorder.class);
        jdbc.execute("create schema content_service");
        jdbc.execute("""
                create table content_service.etl_failed_record(
                    id serial primary key,
                    entity_type smallint,
                    external_id bigint,
                    stage smallint,
                    error_type text,
                    error_message text,
                    payload jsonb,
                    created_at timestamptz default now())
                """);
        jdbc.execute("create table marker(id int)");
    }

    @BeforeEach
    void cleanTables() {
        jdbc.update("truncate content_service.etl_failed_record");
        jdbc.update("truncate marker");
    }

    @Test
    void recordSurvivesOuterRollback() {
        assertThatThrownBy(() -> outer.executeWithoutResult(_ -> {
            jdbc.update("insert into marker(id) values (1)");
            recorder.record(() -> FailedRecord.forRequest(EntityType.CONTENT, 42L, new RuntimeException("boom"), "{}"));
            throw new IllegalStateException("rollback outer");
        })).isInstanceOf(IllegalStateException.class);

        assertThat(jdbc.queryForObject("select count(*) from marker", Integer.class)).isZero();
        assertThat(jdbc.queryForObject("select count(*) from content_service.etl_failed_record", Integer.class))
                .isEqualTo(1);
    }

    @Test
    void factoryFailureIsSwallowed() {
        recorder.record(() -> {
            throw new IllegalStateException("factory broken");
        });

        assertThat(jdbc.queryForObject("select count(*) from content_service.etl_failed_record", Integer.class))
                .isZero();
    }

    @Configuration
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
        FailedRecordsRepository failedRecordsRepository(JdbcTemplate jdbcTemplate) {
            return new FailedRecordsRepository(jdbcTemplate);
        }

        @Bean
        FailedRecordRecorder failedRecordRecorder(FailedRecordsRepository repository, PlatformTransactionManager tm) {
            return new FailedRecordRecorder(repository, tm);
        }
    }
}
