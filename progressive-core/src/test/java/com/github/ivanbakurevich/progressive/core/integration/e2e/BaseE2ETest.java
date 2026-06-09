package com.github.ivanbakurevich.progressive.core.integration.e2e;

import com.github.ivanbakurevich.progressive.core.annotation.E2E;
import com.github.ivanbakurevich.progressive.core.util.constants.SpringProfile;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.Map;

@E2E
@Testcontainers
public abstract class BaseE2ETest {

    @Container
    @ServiceConnection // Автоматически подменит spring.datasource.url/user/pass
    protected static final PostgreSQLContainer POSTGRES_CONTAINER = new PostgreSQLContainer("postgres:15-alpine");

    @Container
    protected static final GenericContainer<?> REDIS_CONTAINER = new GenericContainer<>("redis:7-alpine")
            .withExposedPorts(6379);

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("test.redis.host", REDIS_CONTAINER::getHost);
        registry.add("test.redis.port", () -> REDIS_CONTAINER.getMappedPort(6379));
    }

    protected static Map<String, String> defaultContainersEnv() {
        return Map.of(
                "POSTGRES_URL", POSTGRES_CONTAINER.getJdbcUrl(),
                "POSTGRES_USERNAME", POSTGRES_CONTAINER.getUsername(),
                "POSTGRES_PASSWORD", POSTGRES_CONTAINER.getPassword(),
                "REDIS_HOST", REDIS_CONTAINER.getHost(),
                "REDIS_PORT", String.valueOf(REDIS_CONTAINER.getMappedPort(6379)),
                "spring.profiles.include", SpringProfile.INTEGRATION_E2E_TEST

        );
    }
}
