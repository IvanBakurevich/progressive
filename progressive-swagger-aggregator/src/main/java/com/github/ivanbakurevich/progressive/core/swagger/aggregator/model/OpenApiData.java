package com.github.ivanbakurevich.progressive.core.swagger.aggregator.model;

import java.time.LocalDateTime;

public record OpenApiData(
        String openApiRawJson,
        LocalDateTime fetchedAt,
        String instanceId,
        String eTag
) {}