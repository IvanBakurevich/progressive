package com.github.ivanbakurevich.progressive.core.swagger.aggregator.config;

import com.github.ivanbakurevich.progressive.core.swagger.aggregator.model.OpenApiData;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfig {

    @Bean
    public ReactiveRedisTemplate<String, OpenApiData> reactiveRedisTemplate(ReactiveRedisConnectionFactory factory) {
        StringRedisSerializer keySerializer = new StringRedisSerializer();
        JacksonJsonRedisSerializer<OpenApiData> valueSerializer = new JacksonJsonRedisSerializer<>(OpenApiData.class);
        RedisSerializationContext<String, OpenApiData> context = RedisSerializationContext
                .<String, OpenApiData>newSerializationContext(keySerializer)
                .value(valueSerializer)
                .build();

        return new ReactiveRedisTemplate<>(factory, context);
    }
}
