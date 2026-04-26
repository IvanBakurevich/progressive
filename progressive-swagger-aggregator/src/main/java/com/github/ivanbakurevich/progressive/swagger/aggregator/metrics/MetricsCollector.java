package com.github.ivanbakurevich.progressive.swagger.aggregator.metrics;

import com.github.ivanbakurevich.progressive.swagger.aggregator.util.constants.Metrics;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tag;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class MetricsCollector {

    private final MeterRegistry registry;

    private final AtomicInteger discoveryCount = new AtomicInteger(0);
    private final AtomicInteger cacheOnlyCount = new AtomicInteger(0);

    public MetricsCollector(MeterRegistry registry) {
        this.registry = registry;
        registerMetrics();
    }

    public void recordFetchSuccess(String serviceId) {
        recordFetch(serviceId, Metrics.Outcomes.SUCCESS, Metrics.Reasons.NONE);
    }

    public void recordFetchError(String serviceId, Throwable e) {
        recordFetch(serviceId, Metrics.Outcomes.FAILURE, determineReason(e));
    }

    public void recordFetchFlow(String serviceId, String flow) {
        registry.counter(Metrics.Names.FETCH_FLOW_TOTAL,
                        Metrics.Tags.SERVICE_ID, serviceId,
                        Metrics.Tags.FLOW, flow)
                .increment();
    }

    public void recordFallbackCause(String serviceId, Throwable e) {
        registry.counter(Metrics.Names.FETCH_FALLBACK_CAUSE_TOTAL,
                        Metrics.Tags.SERVICE_ID, serviceId,
                        Metrics.Tags.CAUSE, e.getClass().getSimpleName())
                .increment();
    }

    public void reportRegistryCount(int discovery, int cacheOnly) {
        discoveryCount.set(discovery);
        cacheOnlyCount.set(cacheOnly);
    }

    private void registerMetrics() {
        registry.gauge(Metrics.Names.REGISTRY_SERVICES_COUNT,
                List.of(Tag.of(Metrics.Tags.SOURCE, Metrics.Sources.DISCOVERY)), discoveryCount);

        registry.gauge(Metrics.Names.REGISTRY_SERVICES_COUNT,
                List.of(Tag.of(Metrics.Tags.SOURCE, Metrics.Sources.CACHE_ONLY)), cacheOnlyCount);
    }

    private void recordFetch(String serviceId, String outcome, String reason) {
        registry.counter(Metrics.Names.FETCH_TOTAL,
                        Metrics.Tags.SERVICE_ID, serviceId,
                        Metrics.Tags.OUTCOME, outcome,
                        Metrics.Tags.REASON, reason)
                .increment();
    }

    private String determineReason(Throwable e) {
        //todo добавить маппинги исключений на константы причин
        return e.getClass().getSimpleName();
    }


}
