package com.github.ivanbakurevich.progressive.swagger.aggregator.service;

import com.github.ivanbakurevich.progressive.swagger.aggregator.util.constants.DiscoveryClientMetadata;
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
                .filter(this::isExposePublicSwagger)
                .collect(Collectors.toSet());
    }

    public boolean isExposePublicSwagger(String serviceId) {
        return discoveryClient.getInstances(serviceId).stream()
                .map(ServiceInstance::getMetadata)
                .filter(Objects::nonNull)
                .map(metadata -> metadata.get(DiscoveryClientMetadata.EXPOSE_PUBLIC_SWAGGER))
                .anyMatch(Boolean::parseBoolean);
    }

    public boolean hasAtLeastOneAliveInstance(String serviceId) {
        return !discoveryClient.getInstances(serviceId).isEmpty();
    }
}
