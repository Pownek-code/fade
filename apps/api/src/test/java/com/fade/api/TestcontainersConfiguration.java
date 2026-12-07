package com.fade.api;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * A real PostgreSQL for tests that start the whole application.
 *
 * <p>Import it with {@code @Import(TestcontainersConfiguration.class)}. Spring starts the
 * container once and reuses it for every test class that imports this configuration (same
 * context = same container).
 *
 * <p>{@code @ServiceConnection} makes Spring Boot connect to this container instead of using
 * {@code spring.datasource.*}: it reads the container's random host port, user and password
 * and builds the connection from them. No DB_URL needed in tests.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgres() {
        // Same image as docker-compose.yml, so tests run on the same Postgres version.
        return new PostgreSQLContainer("postgres:18");
    }
}
