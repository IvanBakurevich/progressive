package com.github.ivanbakurevich.progressive.core.util.constants;

import lombok.experimental.UtilityClass;

@UtilityClass
public final class SpringProfile {

    // Окружения
    public final String LOCAL = "local";
    public final String DEV = "dev";
    public final String PROD = "prod";


    // Тестовые профили
    /**
     * Для Slice-тестов (H2, Flyway OFF, ddl-auto: create)
     */
    public final String INTEGRATION_SLICE_TEST = "integration-slice-test";
    /**
     * Для E2E-тестов (Postgres, Flyway ON, ddl-auto: validate)
     */
    public final String INTEGRATION_E2E_TEST = "integration-e2e-test";
    /**
     * Профиль-модификатор для выключения Spring Security в Slice-тестах контроллеров
     */
    public final String NO_SECURITY = "no-security";
}
