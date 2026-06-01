package com.github.ivanbakurevich.progressive.core.config.diagnostics;

import com.github.ivanbakurevich.progressive.core.config.properties.DiagnosticsProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class DevelopmentFeaturesDiagnosticsListener {

    public static final String ERROR_TEMPLATE = """
            
            ===============================================================================
            CRITICAL SECURITY BLOCK: Non-production configuration detected on startup!
            The application is configured to fail when development features are active.
            Active features found:
            %s
            ===============================================================================""";
    public static final String LOG_MESSAGE_TEMPLATE = "Development features detected. Active features:\n{}";

    public static final String FEATURE_LINE_TEMPLATE = "   %s - %s";


    private final List<DevelopmentFeature> developmentFeatures;
    private final DiagnosticsProperties diagnosticsProperties;

    @EventListener(ApplicationReadyEvent.class)
    public void logActiveFeatures() {
        if (developmentFeatures.isEmpty()) {
            return;
        }

        String formattedFeatures = developmentFeatures.stream()
                .map(f -> String.format(FEATURE_LINE_TEMPLATE, f.getName(), f.getDescription()))
                .collect(Collectors.joining(",\n"));

        if (Boolean.TRUE.equals(diagnosticsProperties.getFailOnDevFeatures())) {
            String errorMessage = ERROR_TEMPLATE
                    .formatted(formattedFeatures);

            throw new IllegalStateException(errorMessage);
        }

        if (Boolean.TRUE.equals(diagnosticsProperties.getLogDevFeatures())) {
            log.warn(LOG_MESSAGE_TEMPLATE, formattedFeatures);
        }
    }
}
