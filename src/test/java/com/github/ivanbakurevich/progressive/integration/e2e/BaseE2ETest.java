package com.github.ivanbakurevich.progressive.integration.e2e;

import com.github.ivanbakurevich.progressive.util.constants.SpringProfile;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles(SpringProfile.INTEGRATION_E2E_TEST)
@Testcontainers
public abstract class BaseE2ETest {

    @Container
    @ServiceConnection // Автоматически подменит spring.datasource.url/user/pass
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:15-alpine");

}
