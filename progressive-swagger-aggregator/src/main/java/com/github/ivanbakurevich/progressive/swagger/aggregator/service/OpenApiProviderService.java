package com.github.ivanbakurevich.progressive.swagger.aggregator.service;

import com.github.ivanbakurevich.progressive.swagger.aggregator.config.properties.SourceProperties;
import com.github.ivanbakurevich.progressive.swagger.aggregator.customizer.OpenApiDynamicCustomizer;
import com.github.ivanbakurevich.progressive.swagger.aggregator.model.OpenApiData;
import io.swagger.parser.OpenAPIParser;
import io.swagger.v3.core.util.Json;
import io.swagger.v3.oas.models.OpenAPI;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.List;

@Slf4j
@Service
public class OpenApiProviderService {

    private final WebClient webClient;
    private final OpenApiStorageService openApiStorageService;
    private final DiscoveryService discoveryService;
    private final SourceProperties sourceProperties;

    private final List<OpenApiCustomizer> openApiCustomizers;
    private final List<OpenApiDynamicCustomizer> openApiDynamicCustomizers;

    public OpenApiProviderService(@LoadBalanced WebClient.Builder webClientBuilder,
                                  OpenApiStorageService openApiStorageService,
                                  DiscoveryService discoveryService,
                                  SourceProperties sourceProperties,
                                  List<OpenApiCustomizer> openApiCustomizers,
                                  List<OpenApiDynamicCustomizer> openApiDynamicCustomizers) {
        this.webClient = webClientBuilder.build();
        this.openApiStorageService = openApiStorageService;
        this.discoveryService = discoveryService;
        this.sourceProperties = sourceProperties;
        this.openApiCustomizers = openApiCustomizers;
        this.openApiDynamicCustomizers = openApiDynamicCustomizers;
    }

    public Mono<String> loadOpenApi(String serviceId, boolean applyCustomizers) {
        if (!discoveryService.hasAtLeastOneAliveInstance(serviceId)) {
            log.warn("Fast fallback for service {}: no active instances in discovery", serviceId);
            return serveFromFallback(
                    new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "No active instances"),
                    serviceId,
                    applyCustomizers
            );
        }

        return webClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .scheme(sourceProperties.getProtocol())
                        .host(serviceId)
                        .path(sourceProperties.getOpenApiBasePath())
                        .build())
                .headers(headers -> addCachingHeaders(headers, serviceId))
                .exchangeToMono(response -> handleResponse(response, serviceId, applyCustomizers))
                .onErrorResume(e -> serveFromFallback(e, serviceId, applyCustomizers));
    }

    private void addCachingHeaders(org.springframework.http.HttpHeaders headers, String serviceId) {
        openApiStorageService.get(serviceId)
                .map(OpenApiData::eTag)
                .filter(StringUtils::isNotEmpty)
                .ifPresent(headers::setIfNoneMatch);
    }

    private Mono<String> handleResponse(ClientResponse response, String serviceId, boolean applyCustomizers) {
        String instanceId = extractInstanceId(response);

        if (response.statusCode().equals(HttpStatus.NOT_MODIFIED)) {
            return Mono.justOrEmpty(openApiStorageService.updateAfterSync(serviceId, instanceId))
                    .map(data -> applyCustomizersIfRequired(data, true, applyCustomizers))
                    .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND)));
        }

        String newETag = response.headers().asHttpHeaders().getETag();
        return response.bodyToMono(String.class)
                .map(json -> openApiStorageService.put(serviceId, json, instanceId, newETag))
                .map(data -> applyCustomizersIfRequired(data, true, applyCustomizers));
    }

    private Mono<String> serveFromFallback(Throwable e, String serviceId, boolean applyCustomizers) {
        log.warn("Failed to fetch documentation for service: {}. Error: {}. Using cache...", serviceId, e.getMessage());
        return Mono.justOrEmpty(openApiStorageService.get(serviceId))
                .map(data -> applyCustomizersIfRequired(data, false, applyCustomizers))
                .switchIfEmpty(Mono.error(new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE, "Service down and no cache found")));
    }

    private String extractInstanceId(ClientResponse response) {
        URI uri = response.request().getURI();
        return uri.getHost() + ":" + uri.getPort();
    }

    private String applyCustomizersIfRequired(OpenApiData openApiData, boolean isLive, boolean applyCustomizers) {
        if (!applyCustomizers) {
            log.debug("Skip applying customizers and return raw OpenAPI for service: {}", openApiData.instanceId());
            return openApiData.openApiRawJson();
        }
        return applyCustomizers(openApiData, isLive);
    }

    private String applyCustomizers(OpenApiData openApiData, boolean isLive) {
        var result = new OpenAPIParser().readContents(openApiData.openApiRawJson(), null, null);
        OpenAPI openApi = result.getOpenAPI();

        if (openApi == null) {
            log.error("Failed to parse OpenAPI JSON for service: {}, return without applying customizers", openApiData.instanceId());
            return openApiData.openApiRawJson();
        }

        openApiCustomizers.forEach(customizer -> customizer.customise(openApi));
        openApiDynamicCustomizers.forEach(customizer -> customizer.customise(openApi, openApiData, isLive));
        log.debug("Applied customizers on OpenAPI for service: {}", openApiData.instanceId());
        return Json.pretty(openApi);
    }
}
