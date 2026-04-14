package com.github.ivanbakurevich.progressive.swagger.aggregator.controller;

import com.github.ivanbakurevich.progressive.swagger.aggregator.service.OpenApiAggregatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/proxy/docs")
@RequiredArgsConstructor
public class SwaggerApiController {
    private final OpenApiAggregatorService aggregatorService;

    @GetMapping("/{serviceId}")
    public Mono<String> getServiceDocs(@PathVariable String serviceId) {
        return aggregatorService.fetchAndProcess(serviceId);
    }

    //TODO а нужно ли?
    @GetMapping("/info")
    public Mono<String> getInfoDocs() {
        return Mono.just("""
        {
          "openapi": "3.0.0",
          "info": {
            "title": "API Gateway / Swagger Aggregator",
            "description": "В данный момент нет доступных микросервисов. Проверьте статус системы или Discovery Server.",
            "version": "1.0.0"
          },
          "paths": {}
        }
        """);
    }
}