package com.github.ivanbakurevich.progressive.swagger.aggregator.service;

import com.github.ivanbakurevich.progressive.swagger.aggregator.config.properties.DiscoveryProperties;
import com.github.ivanbakurevich.progressive.swagger.aggregator.util.constants.DiscoveryClientMetadata;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.properties.SwaggerUiConfigProperties;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.springdoc.core.properties.AbstractSwaggerUiConfigProperties.SwaggerUrl;

@Service
@RequiredArgsConstructor
@Slf4j
public class SwaggerRegistrySynchronizer {

    private final DiscoveryClient discoveryClient;
    private final SwaggerUiConfigProperties swaggerUiProperties;
    private final OpenApiStorageService storageService;
    private final OpenApiProviderService aggregatorService;
    private final DiscoveryProperties discoveryProperties;

    @EventListener(ApplicationReadyEvent.class)
    public void onStartup() {
        log.info("Performing initial OpenAPI discovery and fetch...");
        runDiscovery(discoveryProperties.isFetchOpenapiOnStartup());
    }

    @Scheduled(
            fixedDelayString = "#{@discoveryProperties.updateDelaySeconds}",
            initialDelayString = "#{@discoveryProperties.updateDelaySeconds}",
            timeUnit = TimeUnit.SECONDS)
    public void onScheduledRefresh() {
        log.info("Performing scheduled OpenAPI refresh...");
        runDiscovery(discoveryProperties.isFetchOpenapiOnRefresh());
    }


    private void runDiscovery(boolean fetchOpenApi) {
        if (swaggerUiProperties.getUrls() == null) {
            swaggerUiProperties.setUrls(new HashSet<>());
        }
        Set<String> discoveryServices = discoveryClient.getServices().stream()
                .filter(this::isExposePublicSwagger)
                .collect(Collectors.toSet());
        log.debug("Discovery found {} services with exposed OpenAPI: {}", discoveryServices.size(), discoveryServices);
        Set<String> cachedServices = storageService.getAllServiceIds();
        log.debug("Cache contains {} services: {}", cachedServices.size(), cachedServices);

        Set<String> allVisibleServices = Stream.concat(
                        discoveryServices.stream(),
                        cachedServices.stream()
                )
                .collect(Collectors.toSet());
        log.info("Starting refresh for services: {}", allVisibleServices);
        log.debug("Starting refresh (update UI list = {}, fetch OpenAPI = {}) for services: {}",
                true, fetchOpenApi, allVisibleServices);


        allVisibleServices.forEach(serviceId -> {
            updateSwaggerUiList(serviceId);
            if (fetchOpenApi) {
                aggregatorService.loadOpenApi(serviceId, false)
                        .doOnSuccess(json -> log.debug("Fetch OpenAPI successful for service: {}", serviceId))
                        .doOnError(e -> log.warn("Fetch OpenAPI failed for service: {}", serviceId))
                        .subscribe();
            }
        });
    }


    private void updateSwaggerUiList(String serviceId) {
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

    private boolean isExposePublicSwagger(String serviceId) {
        return discoveryClient.getInstances(serviceId).stream()
                .map(ServiceInstance::getMetadata)
                .filter(Objects::nonNull)
                .map(metadata -> metadata.get(DiscoveryClientMetadata.EXPOSE_PUBLIC_SWAGGER))
                .anyMatch(Boolean::parseBoolean);
    }
}
