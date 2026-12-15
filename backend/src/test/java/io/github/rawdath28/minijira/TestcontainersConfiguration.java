package io.github.rawdath28.minijira;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Pendant les tests, Testcontainers démarre un VRAI PostgreSQL 17 dans Docker,
 * tout neuf, puis le jette à la fin. Les tests ne dépendent donc ni de ta
 * base locale ni de ses données.
 *
 * {@code @ServiceConnection} : Spring Boot branche automatiquement la
 * datasource sur ce conteneur (URL, utilisateur, mot de passe).
 *
 * Prérequis : Docker Desktop doit être lancé.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgresContainer() {
        return new PostgreSQLContainer("postgres:17");
    }
}
