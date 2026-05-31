package com.github.ivanbakurevich.progressive.core.swagger.aggregator.service;

import com.github.ivanbakurevich.progressive.core.swagger.aggregator.util.constants.DiscoveryClientMetadata;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DiscoveryService {

    private final DiscoveryClient discoveryClient;

    public Set<String> getPublicServiceIds() {
        return discoveryClient.getServices().stream()
                .filter(this::isPublicSwaggerExposed)
                .collect(Collectors.toSet());
    }

    public boolean isPublicSwaggerExposed(String serviceId) {
        return discoveryClient.getInstances(serviceId).stream()
                .map(ServiceInstance::getMetadata)
                .filter(Objects::nonNull)
                .map(metadata -> metadata.get(DiscoveryClientMetadata.EXPOSE_PUBLIC_SWAGGER))
                .anyMatch(Boolean::parseBoolean);
    }

    public boolean hasAliveInstance(String serviceId) {
        return !discoveryClient.getInstances(serviceId).isEmpty();
    }
}
