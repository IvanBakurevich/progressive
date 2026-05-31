package com.github.ivanbakurevich.progressive.core.swagger.aggregator.service;

import com.github.ivanbakurevich.progressive.core.swagger.aggregator.config.properties.SourceProperties;
import com.github.ivanbakurevich.progressive.core.swagger.aggregator.customizer.OpenApiDynamicCustomizer;
import com.github.ivanbakurevich.progressive.core.swagger.aggregator.metrics.MetricsCollector;
import com.github.ivanbakurevich.progressive.core.swagger.aggregator.model.OpenApiData;
import com.github.ivanbakurevich.progressive.core.swagger.aggregator.util.constants.Metrics;
import io.swagger.parser.OpenAPIParser;
import io.swagger.v3.core.util.Json;
import io.swagger.v3.oas.models.OpenAPI;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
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
    private final OpenApiCacheService openApiCacheService;
    private final DiscoveryService discoveryService;
    private final SourceProperties sourceProperties;
    private final MetricsCollector metricsCollector;
    private final List<OpenApiCustomizer> openApiCustomizers;
    private final List<OpenApiDynamicCustomizer> openApiDynamicCustomizers;

    public OpenApiProviderService(@LoadBalanced WebClient.Builder webClientBuilder,
                                  OpenApiCacheService openApiCacheService,
                                  DiscoveryService discoveryService,
                                  SourceProperties sourceProperties,
                                  MetricsCollector metricsCollector,
                                  List<OpenApiCustomizer> openApiCustomizers,
                                  List<OpenApiDynamicCustomizer> openApiDynamicCustomizers) {
        this.webClient = webClientBuilder.build();
        this.openApiCacheService = openApiCacheService;
        this.discoveryService = discoveryService;
        this.sourceProperties = sourceProperties;
        this.metricsCollector = metricsCollector;
        this.openApiCustomizers = openApiCustomizers;
        this.openApiDynamicCustomizers = openApiDynamicCustomizers;
    }

    public Mono<String> fetchOpenApi(String serviceId, boolean applyCustomizers) {
        return Mono.defer(() -> {
                    if (!discoveryService.hasAliveInstance(serviceId)) {
                        log.warn("Fetch OpenAPI fast fallback for service {}: no active instances in discovery", serviceId);
                        return serveFromFallback(
                                new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "No active instances"),
                                serviceId,
                                applyCustomizers
                        );
                    }
                    return openApiCacheService.get(serviceId)
                            .doOnNext(data -> log.debug("Cache hit for service: {}, ETag: {}", serviceId, data.eTag()))
                            .map(OpenApiData::eTag)
                            .filter(StringUtils::isNotEmpty)
                            .flatMap(eTag -> executeRequest(serviceId, applyCustomizers, eTag))
                            .switchIfEmpty(Mono.defer(() -> executeRequest(serviceId, applyCustomizers, null)));

                })
                .doOnSuccess(openApi -> {
                    log.debug("Fetch OpenAPI completed successful for service: {}", serviceId);
                    metricsCollector.recordFetchSuccess(serviceId);
                })
                .doOnError(e -> {
                    log.warn("Fetch OpenAPI completed with error for service: {}. Error: {}", serviceId, e.getMessage());
                    metricsCollector.recordFetchError(serviceId, e);
                });
    }

    private Mono<String> executeRequest(String serviceId, boolean applyCustomizers, String eTag) {
        return webClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .scheme(sourceProperties.getProtocol())
                        .host(serviceId)
                        .path(sourceProperties.getOpenApiBasePath())
                        .build())
                .headers(headers -> addCachingHeaders(headers, eTag))
                .exchangeToMono(response -> handleResponse(response, serviceId, applyCustomizers))
                .onErrorResume(e -> serveFromFallback(e, serviceId, applyCustomizers));
    }

    private void addCachingHeaders(org.springframework.http.HttpHeaders headers, String eTag) {
        if (StringUtils.isNotEmpty(eTag)) {
            headers.setIfNoneMatch(eTag);
        }
    }

    private Mono<String> handleResponse(ClientResponse response, String serviceId, boolean applyCustomizers) {
        String instanceId = extractInstanceId(response);
        HttpStatusCode status = response.statusCode();

        if (status.equals(HttpStatus.NOT_MODIFIED)) {
            log.info("Status 304 (Not Modified) for service: {}. Updating cache entry partially (timestamp and instanceId)", serviceId);
            metricsCollector.recordFetchFlow(serviceId, Metrics.Flows.FLOW_NETWORK_304);
            return openApiCacheService.updateAfterSync(serviceId, instanceId)
                    .map(data -> applyCustomizersIfRequired(data, true, applyCustomizers))
                    .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND)));
        }

        log.info("Status {} for service: {}. Updating cache entry completely", status.value(), serviceId);
        metricsCollector.recordFetchFlow(serviceId, Metrics.Flows.FLOW_NETWORK_FULL);
        String newETag = response.headers().asHttpHeaders().getETag();
        return response.bodyToMono(String.class)
                .flatMap(json -> openApiCacheService.put(serviceId, json, instanceId, newETag))
                .map(data -> applyCustomizersIfRequired(data, true, applyCustomizers));
    }

    private Mono<String> serveFromFallback(Throwable e, String serviceId, boolean applyCustomizers) {
        log.warn("Going to recover OpenAPI for service {} from cache. Error: {}", serviceId, e.getMessage());
        metricsCollector.recordFallbackCause(serviceId, e);
        return openApiCacheService.get(serviceId)
                .doOnNext(data -> {
                    log.info("Successfully recovered from cache for service: {}", serviceId);
                    metricsCollector.recordFetchFlow(serviceId, Metrics.Flows.FLOW_FALLBACK);
                })
                .map(data -> applyCustomizersIfRequired(data, false, applyCustomizers))
                .switchIfEmpty(Mono.defer(() -> {
                    log.error("Failed to recover service: {}. No entry in cache", serviceId);
                    metricsCollector.recordFetchFlow(serviceId, Metrics.Flows.FLOW_FATAL);
                    return Mono.error(new ResponseStatusException(
                            HttpStatus.SERVICE_UNAVAILABLE, "Service down and no cache found"));
                }));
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
