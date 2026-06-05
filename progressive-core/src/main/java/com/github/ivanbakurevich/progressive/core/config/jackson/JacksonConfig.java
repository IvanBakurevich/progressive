package com.github.ivanbakurevich.progressive.core.config.jackson;


import com.fasterxml.jackson.annotation.JsonTypeInfo;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import tools.jackson.databind.DefaultTyping;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import tools.jackson.databind.jsontype.PolymorphicTypeValidator;
import tools.jackson.databind.module.SimpleModule;

@Configuration
public class JacksonConfig {

    @Bean
    public JsonMapperBuilderCustomizer jsonMapperBuilderCustomizer() {
        return builder -> {
            SimpleModule booleanModule = new SimpleModule()
                    .addDeserializer(Boolean.class, new BooleanDeserializer());

            builder.disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS)
                    .addModule(booleanModule);
        };
    }

    @Bean
    @Primary
    public JsonMapper jsonMapper(JsonMapper.Builder builder) {
        return builder.build();
    }

    @Bean
    @CacheJson
    public JsonMapper cacheJsonMapper(JsonMapper.Builder builder) {
        PolymorphicTypeValidator typeValidator = BasicPolymorphicTypeValidator.builder()
                .allowIfSubType("java.util.")
                .allowIfSubType("com.github.ivanbakurevich.progressive.")
                .build();

        builder
                .addMixIn(Object.class, RedisPolymorphicMixin.class)
                .activateDefaultTypingAsProperty(
                        typeValidator,
                        DefaultTyping.OBJECT_AND_NON_CONCRETE,
                        "@class"
                );
        return builder.build();
    }

    // Принудительная генерация поля @class
    @JsonTypeInfo(
            use = JsonTypeInfo.Id.CLASS,
            include = JsonTypeInfo.As.PROPERTY,
            property = "@class"
    )
    private interface RedisPolymorphicMixin {
    }

}
