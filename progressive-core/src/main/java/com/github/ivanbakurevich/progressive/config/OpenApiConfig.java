package com.github.ivanbakurevich.progressive.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI progressiveOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Progressive API")
                        .description("API каталога упражнений и оборудования")
                        .version("0.0.1"));
    }
}
