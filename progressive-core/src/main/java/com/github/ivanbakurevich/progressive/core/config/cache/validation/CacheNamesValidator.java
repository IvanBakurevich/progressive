package com.github.ivanbakurevich.progressive.core.config.cache.validation;

import com.github.ivanbakurevich.progressive.core.config.properties.CacheProperties;
import com.github.ivanbakurevich.progressive.core.util.ConstantExtractor;
import com.github.ivanbakurevich.progressive.core.util.constants.CacheNames;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@RequiredArgsConstructor
public class CacheNamesValidator implements ConstraintValidator<ValidCacheNames, Map<String, Duration>> {

    private static final Set<String> VALID_CACHE_NAMES = ConstantExtractor.extractStringConstants(CacheNames.class);

    private final Environment environment;

    @Override
    public boolean isValid(Map<String, Duration> ttls, ConstraintValidatorContext context) {
        String propertyKey = CacheProperties.CONFIG_PREFIX + ".disable-ttls-name-validation";
        boolean isDisableValidation = environment.getProperty(propertyKey, Boolean.class, false);

        if (isDisableValidation) {
            log.debug("Cache names validation disabled");
            return true;
        }

        if (ttls == null || ttls.isEmpty()) {
            log.debug("Cache names validation passed: no ttls");
            return true;
        }

        List<String> invalidCacheNames = ttls.keySet().stream()
                .filter(name -> !VALID_CACHE_NAMES.contains(name))
                .toList();

        if (invalidCacheNames.isEmpty()) {
            log.debug("Cache names validation passed: all cache names in ttls are valid");
            return true;
        }


        String errorMessage = String.format(
                "Unknown cache names found in properties: %s. Allowed values declared in code: %s",
                invalidCacheNames, VALID_CACHE_NAMES
        );
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(errorMessage)
                .addConstraintViolation();
        return false;
    }
}
