package com.github.ivanbakurevich.progressive.core.integration.e2e;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

@Tag("smoke")
@DisplayName("E2E: Smoke Test - Infrastructure")
@AutoConfigureWebTestClient
class InfrastructureSmokeTest extends BaseE2ETest {

    private static final String API_DOCS_PATH = "/api/documentation";
    private static final String API_WORKOUTS_V1_PATH = "/api/v1/workouts";

    @Autowired
    private WebTestClient webClient;

    @Test
    @DisplayName("Health: Application and DB status should be UP")
    void healthCheckShouldBeUp() {
        webClient.get().uri("/actuator/health")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.status").isEqualTo("UP")
                .jsonPath("$.components.db.status").isEqualTo("UP")
                .jsonPath("$.components.db.details.database").isEqualTo("PostgreSQL")
                .jsonPath("$.components.livenessState.status").isEqualTo("UP")
                .jsonPath("$.components.readinessState.status").isEqualTo("UP");
    }

    @Test
    @DisplayName("Database: All Flyway migrations must be SUCCESS")
    void databaseMigrationsShouldBeValid() {
        webClient.get().uri("/actuator/flyway")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.contexts.*.flywayBeans.*.migrations").isNotEmpty()
                .jsonPath("$.contexts.*.flywayBeans.*.migrations[?(@.state != 'SUCCESS')]").isEmpty();
    }

    @Test
    @DisplayName("Documentation: OpenAPI JSON and Swagger UI should be available")
    void documentationShouldBeAvailable() {
        webClient.get().uri(API_DOCS_PATH)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.openapi").exists()
                .jsonPath("$.info.title").isEqualTo("Progressive API")
                .jsonPath(String.format("$.paths['%s']", API_WORKOUTS_V1_PATH)).exists();

        webClient.get().uri(API_DOCS_PATH + "/swagger-ui/index.html")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.TEXT_HTML);
    }

    @Test
    @DisplayName("Monitoring: Prometheus metrics endpoint should be active")
    void metricsShouldBeExported() {
        webClient.get().uri("/actuator/prometheus")
                .exchange()
                .expectStatus().isOk();
    }

}
