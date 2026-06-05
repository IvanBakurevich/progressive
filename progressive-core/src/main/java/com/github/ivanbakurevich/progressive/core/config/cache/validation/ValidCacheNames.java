package com.github.ivanbakurevich.progressive.core.config.cache.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

@Documented
@Constraint(validatedBy = CacheNamesValidator.class)
@Target({FIELD})
@Retention(RUNTIME)
public @interface ValidCacheNames {
    String message() default "Invalid cache name found in configuration";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
