package com.github.ivanbakurevich.progressive.core.swagger.aggregator.customizer;

import com.github.ivanbakurevich.progressive.core.swagger.aggregator.model.OpenApiData;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;

@Component
public class DescriptionMetadataOpenApiDynamicCustomizer implements OpenApiDynamicCustomizer {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    @Override
    public void customise(OpenAPI openApi, OpenApiData data, boolean isLive) {
        String status = isLive ? "✅ LIVE" : "⚠️ OFFLINE (Cached)";
        String time = data.fetchedAt().format(FORMATTER);

        String metadata = String.format("%s | Synced: %s | Instance: %s",
                status, time, data.instanceId());

        if (openApi.getInfo() == null) {
            openApi.setInfo(new Info());
        }

        String originalDescription = openApi.getInfo().getDescription();
        openApi.getInfo().setDescription(metadata + "\n\n" + (originalDescription != null ? originalDescription : ""));
    }
}
