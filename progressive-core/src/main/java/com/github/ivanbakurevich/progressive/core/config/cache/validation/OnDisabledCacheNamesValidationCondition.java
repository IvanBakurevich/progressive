package com.github.ivanbakurevich.progressive.core.config.cache.validation;

import com.github.ivanbakurevich.progressive.core.config.properties.CacheProperties;
import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.type.AnnotatedTypeMetadata;

public class OnDisabledCacheNamesValidationCondition implements Condition {

    @Override
    public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
        String propertyKey = CacheProperties.CONFIG_PREFIX + ".disable-name-validation";
        return context.getEnvironment().getProperty(propertyKey, Boolean.class, false);
    }
}
