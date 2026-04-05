package com.github.ivanbakurevich.progressive.gateway.openapi.controller;

import com.github.ivanbakurevich.progressive.gateway.config.properties.OpenApiServicesProperties;
import com.github.ivanbakurevich.progressive.gateway.openapi.service.OpenApiAggregatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
@RestController
@RequestMapping("/proxy/docs")
public class OpenApiProxyController {
    private final OpenApiAggregatorService aggregatorService;
    private final OpenApiServicesProperties properties;

    @GetMapping("/{serviceId}")
    public Mono<String> getDocs(@PathVariable String serviceId) {
        return Mono.justOrEmpty(properties.getServices().get(serviceId))
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, String.format("Service '%s' docs not found", serviceId))))
                .flatMap(info -> aggregatorService.fetchAndProcess(serviceId, info.getUrl() + "/api/documentation"));
    }
}
