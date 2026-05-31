package com.github.ivanbakurevich.progressive.core.swagger.aggregator.service;

import com.github.ivanbakurevich.progressive.core.swagger.aggregator.config.properties.CacheProperties;
import com.github.ivanbakurevich.progressive.core.swagger.aggregator.model.OpenApiData;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OpenApiCacheService {

    private final ReactiveRedisTemplate<String, OpenApiData> redisTemplate;
    private final CacheProperties cacheProperties;

    public Mono<OpenApiData> put(String serviceId, String json, String instanceId, String eTag) {
        OpenApiData entry = new OpenApiData(json, LocalDateTime.now(), instanceId, eTag);
        return redisTemplate.opsForValue()
                .set(cacheProperties.getPrefix() + serviceId, entry, cacheProperties.getTtl())
                .thenReturn(entry);
    }

    public Mono<OpenApiData> get(String serviceId) {
        return redisTemplate.opsForValue().get(cacheProperties.getPrefix() + serviceId);
    }

    public Flux<String> getAllServiceIds() {
        return redisTemplate.keys(cacheProperties.getPrefix() + "*")
                .map(key -> key.replace(cacheProperties.getPrefix(), ""));
    }

    public Mono<Boolean> remove(String serviceId) {
        return redisTemplate.opsForValue().delete(cacheProperties.getPrefix() + serviceId);
    }

    //todo поработать над нэймингом, пут передавать мб модель. updateAndGet()? обновлять только поля записи, а не все поле?
    public Mono<OpenApiData> updateAfterSync(String serviceId, String instanceId) {
        return get(serviceId)
                .flatMap(cached -> {
                    OpenApiData updated = new OpenApiData(
                            cached.openApiRawJson(),
                            LocalDateTime.now(),
                            instanceId,
                            cached.eTag()
                    );
                    return put(serviceId, updated.openApiRawJson(), instanceId, updated.eTag());
                });
    }
}
