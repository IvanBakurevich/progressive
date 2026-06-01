package com.github.ivanbakurevich.progressive.core.config.diagnostics;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Validate;

public record SimpleDevelopmentFeature(String name, String description) implements DevelopmentFeature {

    public static DevelopmentFeature of(String name, String description) {
        return new SimpleDevelopmentFeature(name, description);
    }

    public SimpleDevelopmentFeature {
        Validate.isTrue(StringUtils.isNotBlank(name), "name cannot be blank");
        Validate.isTrue(StringUtils.isNotBlank(description), "description cannot be blank");
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription() {
        return description;
    }
}
