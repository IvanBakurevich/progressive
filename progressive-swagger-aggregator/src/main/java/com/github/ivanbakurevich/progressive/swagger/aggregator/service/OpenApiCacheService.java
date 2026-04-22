package com.github.ivanbakurevich.progressive.swagger.aggregator.service;

import com.github.ivanbakurevich.progressive.swagger.aggregator.model.OpenApiData;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OpenApiCacheService {

    private static final String REDIS_KEY_PREFIX = "openapi:cache:";

    private final ReactiveRedisTemplate<String, OpenApiData> redisTemplate;

    public Mono<OpenApiData> put(String serviceId, String json, String instanceId, String eTag) {
        OpenApiData entry = new OpenApiData(json, LocalDateTime.now(), instanceId, eTag);
        return redisTemplate.opsForValue()
                .set(REDIS_KEY_PREFIX + serviceId, entry)
                .thenReturn(entry);
    }

    public Mono<OpenApiData> get(String serviceId) {
        return redisTemplate.opsForValue().get(REDIS_KEY_PREFIX + serviceId);
    }

    public Flux<String> getAllServiceIds() {
        return redisTemplate.keys(REDIS_KEY_PREFIX + "*")
                .map(key -> key.replace(REDIS_KEY_PREFIX, ""));
    }

    public Mono<Boolean> remove(String serviceId) {
        return redisTemplate.opsForValue().delete(REDIS_KEY_PREFIX + serviceId);
    }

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
