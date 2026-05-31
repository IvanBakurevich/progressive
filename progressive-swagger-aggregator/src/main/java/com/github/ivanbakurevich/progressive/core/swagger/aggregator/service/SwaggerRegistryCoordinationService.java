package com.github.ivanbakurevich.progressive.core.swagger.aggregator.service;

import com.github.ivanbakurevich.progressive.core.swagger.aggregator.config.properties.SynchronizationProperties;
import com.github.ivanbakurevich.progressive.core.swagger.aggregator.metrics.MetricsCollector;
import io.micrometer.observation.annotation.Observed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.properties.SwaggerUiConfigProperties;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.springdoc.core.properties.AbstractSwaggerUiConfigProperties.SwaggerUrl;

@Service
@RequiredArgsConstructor
@Slf4j
public class SwaggerRegistryCoordinationService {

    private final SynchronizationProperties synchronizationProperties;
    private final SwaggerUiConfigProperties swaggerUiProperties;
    private final OpenApiCacheService openApiCacheService;
    private final OpenApiProviderService openApiProviderService;
    private final DiscoveryService discoveryService;
    private final MetricsCollector metricsCollector;

    @Observed(name = "openapi.registry.sync", lowCardinalityKeyValues = {"type", "startup"})
    @EventListener(ApplicationReadyEvent.class)
    public void onStartup() {
        log.info("Performing initial OpenAPI discovery and fetch...");
        syncRegistry(synchronizationProperties.isFetchOpenapiOnStartup());
    }

    @Observed(name = "openapi.registry.sync", lowCardinalityKeyValues = {"type", "scheduled"})
    @Scheduled(
            fixedDelayString = "#{@synchronizationProperties.syncIntervalSeconds}",
            initialDelayString = "#{@synchronizationProperties.syncIntervalSeconds}",
            timeUnit = TimeUnit.SECONDS)
    public void onScheduledRefresh() {
        log.info("Performing scheduled OpenAPI refresh...");
        syncRegistry(synchronizationProperties.isFetchOpenapiOnRefresh());
    }


    private void syncRegistry(boolean fetchOpenApi) {
        if (swaggerUiProperties.getUrls() == null) {
            swaggerUiProperties.setUrls(new HashSet<>());
        }
        Set<String> discoveryServices = discoveryService.getPublicServiceIds();
        log.debug("Discovery found {} services with exposed OpenAPI: {}", discoveryServices.size(), discoveryServices);
        Set<String> cachedServices = openApiCacheService.getAllServiceIds()
                .collect(Collectors.toSet())
                .timeout(Duration.ofSeconds(3))
                .onErrorReturn(Collections.emptySet())
                .block();
        if (cachedServices == null) {
            cachedServices = Collections.emptySet();
        }
        log.debug("Cache contains {} services: {}", cachedServices.size(), cachedServices);

        Set<String> allVisibleServices = Stream.concat(
                        discoveryServices.stream(),
                        cachedServices.stream()
                )
                .collect(Collectors.toSet());
        log.info("Starting refresh for services: {}", allVisibleServices);
        log.debug("Starting refresh (update UI list = {}, fetch OpenAPI = {}) for services: {}",
                true, fetchOpenApi, allVisibleServices);
        int cacheOnlyCount = (int) cachedServices.stream()
                .filter(id -> !discoveryServices.contains(id))
                .count();
        metricsCollector.reportRegistryCount(discoveryServices.size(), cacheOnlyCount);

        Flux.fromIterable(allVisibleServices)
                .flatMap(serviceId -> {
                    updateSwaggerUiList(serviceId);
                    if (fetchOpenApi) {
                        return openApiProviderService.fetchOpenApi(serviceId, false)
                                .onErrorResume(e -> Mono.empty());
                    }
                    return Mono.empty();
                })
                .doOnTerminate(() -> log.info("Full refresh cycle completed"))
                .blockLast();
    }


    private void updateSwaggerUiList(String serviceId) {
        //todo потенциальная ошибка? чистить список и пересобирать, чтобы исключить устаревшее?
        boolean alreadyExists = swaggerUiProperties.getUrls().stream()
                .anyMatch(url -> url.getName().equalsIgnoreCase(serviceId));
        if (alreadyExists) {
            log.debug("Swagger UI group for service is up to date: {}", serviceId);
        } else {
            SwaggerUrl newUrl = new SwaggerUrl(serviceId, "/proxy/docs/" + serviceId, serviceId);
            swaggerUiProperties.getUrls().add(newUrl);
            log.info("Swagger UI group for service created: {}", serviceId);
        }
    }


}
