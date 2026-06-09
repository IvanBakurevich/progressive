package com.github.ivanbakurevich.progressive.core.config.cache;

import com.github.ivanbakurevich.progressive.core.config.cache.validation.OnDisabledCacheNamesValidationCondition;
import com.github.ivanbakurevich.progressive.core.config.diagnostics.DevelopmentFeature;
import com.github.ivanbakurevich.progressive.core.config.diagnostics.SimpleDevelopmentFeature;
import com.github.ivanbakurevich.progressive.core.config.jackson.CacheJson;
import com.github.ivanbakurevich.progressive.core.config.properties.CacheProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import tools.jackson.databind.json.JsonMapper;

import java.util.HashMap;
import java.util.Map;

@EnableCaching
@Configuration
public class CacheConfig {

    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory,
                                          CacheProperties properties,
                                          @CacheJson JsonMapper jsonMapper) {
        GenericJacksonJsonRedisSerializer jsonSerializer = new GenericJacksonJsonRedisSerializer(jsonMapper);
        RedisCacheConfiguration baseConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(properties.getDefaultTtl())
                .disableCachingNullValues()
                .prefixCacheNameWith(properties.getPrefix())
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(jsonSerializer));

        Map<String, RedisCacheConfiguration> cacheConfigurations = new HashMap<>();
        properties.getTtls().forEach((cacheName, ttl) ->
                cacheConfigurations.put(cacheName, baseConfig.entryTtl(ttl))
        );

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(baseConfig)
                .withInitialCacheConfigurations(cacheConfigurations)
                .enableStatistics()
                // todo добавить строгие ключи для кэша + обновить логику конфигурации
//                .disableCreateOnMissingCache()
                .build();
    }

    @Bean
    @Conditional(OnDisabledCacheNamesValidationCondition.class)
    public DevelopmentFeature disabledCacheNamesValidationFeature() {//todo написать тесты на создание/отсутствие бина каждой developmentFeature
        return SimpleDevelopmentFeature.of(
                "Disabled Cache Names Validation",
                "Strict validation of properties cache names against java constants is bypassed. " +
                        "Typing errors in cache names will NOT block application startup."
        );
    }
}
