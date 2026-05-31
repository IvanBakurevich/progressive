package com.github.ivanbakurevich.progressive.core.swagger.aggregator.customizer;

import com.github.ivanbakurevich.progressive.core.swagger.aggregator.model.OpenApiData;
import io.swagger.v3.oas.models.OpenAPI;

public interface OpenApiDynamicCustomizer {
    void customise(OpenAPI openApi, OpenApiData data, boolean isLive);
}
