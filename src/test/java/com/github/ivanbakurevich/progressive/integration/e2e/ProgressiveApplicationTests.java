package com.github.ivanbakurevich.progressive.integration.e2e;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
@DisplayName("E2E: Smoke Test - Context Loading")
class ProgressiveApplicationTests extends BaseE2ETest {

    @Test
    @DisplayName("Application context should load and Flyway migrations should apply")
    void contextLoads() {
    }

}
