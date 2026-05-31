package com.github.ivanbakurevich.progressive.swagger.aggregator.model;

import java.time.LocalDateTime;

public record OpenApiData(
        String openApiRawJson,
        LocalDateTime fetchedAt,
        String instanceId,
        String eTag
) {}