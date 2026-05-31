package com.github.ivanbakurevich.progressive.core.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI progressiveOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Progressive API")
                        .description("API каталога упражнений и оборудования")
                        .version("0.0.1"))
                // Это скроет выбор хостов в UI и зафиксирует контент для ETag.
                .servers(List.of(new Server().url("/")));
    }
}
