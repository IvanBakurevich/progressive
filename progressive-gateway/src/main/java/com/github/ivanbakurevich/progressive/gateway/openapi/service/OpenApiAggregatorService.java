package com.github.ivanbakurevich.progressive.gateway.openapi.service;

import com.github.ivanbakurevich.progressive.gateway.config.properties.OpenApiServicesProperties;
import io.swagger.parser.OpenAPIParser;
import io.swagger.v3.core.util.Json;
import io.swagger.v3.oas.models.OpenAPI;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OpenApiAggregatorService {
    private final WebClient webClient;
    private final List<OpenApiCustomizer> customizers;
    private final OpenApiServicesProperties properties;
    private final OpenAPIParser openApiParser = new OpenAPIParser();
    private final Map<String, Mono<String>> cache = new ConcurrentHashMap<>();


    public OpenApiAggregatorService(WebClient.Builder builder,
                                    List<OpenApiCustomizer> customizers,
                                    OpenApiServicesProperties properties) {
        this.webClient = builder.build();
        this.customizers = customizers;
        this.properties = properties;
    }

    public Mono<String> fetchAndProcess(String serviceId, String targetUrl) {
        return cache.computeIfAbsent(serviceId, id ->
                webClient.get()
                        .uri(targetUrl)
                        .retrieve()
                        .bodyToMono(String.class)
                        .map(this::applyCustomizers)
                        .cache(properties.getCacheTtl())
                        .doOnError(e -> cache.remove(id))
        );
    }

    private String applyCustomizers(String json) {
        var result = openApiParser.readContents(json, null, null);
        OpenAPI openApi = result.getOpenAPI();
        if (openApi == null) return json;

        customizers.forEach(c -> c.customise(openApi));
        return Json.pretty(openApi);
    }
}
