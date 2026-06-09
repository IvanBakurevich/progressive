package com.github.ivanbakurevich.progressive.core.integration.e2e.config.cache;

import com.github.ivanbakurevich.progressive.core.annotation.E2E;
import com.github.ivanbakurevich.progressive.core.config.properties.CacheProperties;
import com.github.ivanbakurevich.progressive.core.integration.e2e.BaseE2ETest;
import com.github.ivanbakurevich.progressive.core.util.constants.CacheNames;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.context.TestPropertySource;

import java.util.Map;
import java.util.Objects;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@E2E
@DisplayName("E2E: Redis Cache Manager Configuration")
@TestPropertySource(properties = {
        "progressive.cache.validation.disable-ttls-name=false",
        "progressive.cache.default-ttl=PT10M",
        "progressive.cache.ttls.equipments=PT5M"
})
class CacheManagerConfigurationE2ETest extends BaseE2ETest {

    private static final int AWAIT_TIMEOUT_SECONDS = 2;
    private static final int TTL_LAG_TOLERANCE_SECONDS = 10;

    @Autowired
    private CacheManager cacheManager;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private CacheProperties cacheProperties;

    @Test
    @DisplayName("Should enforce custom TTL in Redis for explicitly configured cache")
    void shouldEnforceCustomTtlInRedis_WhenCacheIsExplicitlyConfigured() {
        String customCacheName = CacheNames.EQUIPMENTS;
        long expectedCustomTtlInSeconds = cacheProperties.getTtls().get(customCacheName).toSeconds();
        String equipmentsRedisKey = cacheProperties.getPrefix() + customCacheName + "::e2e-test-key-1";

        var equipmentsCache = Objects.requireNonNull(cacheManager.getCache(customCacheName));
        equipmentsCache.put("e2e-test-key-1", "value-1");

        await().atMost(AWAIT_TIMEOUT_SECONDS, SECONDS)
                .untilAsserted(() -> {
                    Long equipmentsTtl = redisTemplate.getExpire(equipmentsRedisKey);
                    assertThat(equipmentsTtl)
                            .isNotNull()
                            .isLessThanOrEqualTo(expectedCustomTtlInSeconds)
                            .isGreaterThan(expectedCustomTtlInSeconds - TTL_LAG_TOLERANCE_SECONDS);
                });
    }

    @Test
    @DisplayName("Should enforce default fallback TTL in Redis for unconfigured dynamic cache")
    void shouldEnforceDefaultTtlInRedis_WhenCacheIsNotExplicitlyConfigured() {
        String defaultCacheName = "custom"; // Оставили как есть по вашей просьбе
        long expectedDefaultTtl = cacheProperties.getDefaultTtl().toSeconds();
        String exercisesRedisKey = cacheProperties.getPrefix() + defaultCacheName + "::e2e-test-key-2";

        var exercisesCache = Objects.requireNonNull(cacheManager.getCache(defaultCacheName));
        exercisesCache.put("e2e-test-key-2", "value-2");

        await().atMost(AWAIT_TIMEOUT_SECONDS, SECONDS)
                .untilAsserted(() -> {
                    Long ttl = redisTemplate.getExpire(exercisesRedisKey);
                    assertThat(ttl)
                            .isNotNull()
                            .isLessThanOrEqualTo(expectedDefaultTtl)
                            .isGreaterThan(expectedDefaultTtl - TTL_LAG_TOLERANCE_SECONDS);
                });
    }
}
