package com.kbrown.RecipeVault;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;

@TestConfiguration(proxyBeanMethods = false)
public class PostgresTestcontainersConfig {

    @Bean 
    @ServiceConnection
    @SuppressWarnings("resource") // Spring closes the container when the test context shuts down
    PostgreSQLContainer postgres() {
        return new PostgreSQLContainer("postgres:latest")      // match your production major version
                .withDatabaseName("recipevault_test");
    }
}
