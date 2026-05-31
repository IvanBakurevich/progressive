package com.github.ivanbakurevich.progressive.core.integration.e2e;

import com.github.ivanbakurevich.progressive.core.annotation.E2E;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@E2E
@Testcontainers
public abstract class BaseE2ETest {

    @Container
    @ServiceConnection // Автоматически подменит spring.datasource.url/user/pass
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:15-alpine");

}
