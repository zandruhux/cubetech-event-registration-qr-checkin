package com.cubetech.eventqr.support;

import java.io.IOException;
import java.io.UncheckedIOException;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistrar;

/**
 * Starts a real local PostgreSQL once per test run and points the app at it,
 * so tests never touch Supabase and need no Docker.
 * Use with {@code @Import(TestDatabaseConfig.class)}.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestDatabaseConfig {

    private static final EmbeddedPostgres POSTGRES = start();

    @Bean
    DynamicPropertyRegistrar testDatabaseProperties() {
        return registry -> {
            registry.add("spring.datasource.url", () -> POSTGRES.getJdbcUrl("postgres", "postgres"));
            registry.add("spring.datasource.username", () -> "postgres");
            registry.add("spring.datasource.password", () -> "postgres");
        };
    }

    private static EmbeddedPostgres start() {
        try {
            return EmbeddedPostgres.start();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not start the test database", e);
        }
    }
}
