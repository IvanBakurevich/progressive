package com.github.ivanbakurevich.progressive.core.config.cache.validation;

import com.github.ivanbakurevich.progressive.core.config.properties.CacheValidationProperties;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.type.AnnotatedTypeMetadata;

public class OnDisabledCacheNamesValidationCondition implements Condition {

    @Override
    public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
        return Binder.get(context.getEnvironment())
                .bind(CacheValidationProperties.CONFIG_PREFIX, CacheValidationProperties.class)
                .orElseGet(CacheValidationProperties::new)
                .getDisableTtlsName();
    }
}
