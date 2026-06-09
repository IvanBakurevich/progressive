package com.github.ivanbakurevich.progressive.core.util;

import java.util.LinkedHashMap;
import java.util.Map;

public final class AppArgs {
    private final Map<String, String> properties = new LinkedHashMap<>();

    private AppArgs(Map<String, String> baseEnv) {
        if (baseEnv != null) {
            properties.putAll(baseEnv);
        }
    }

    public static AppArgs of(Map<String, String> baseEnv) {
        return new AppArgs(baseEnv);
    }

    public AppArgs override(String key, String value) {
        properties.put(key, value);
        return this;
    }

    public AppArgs append(String key, String value) {
        properties.merge(key, value, (oldVal, newVal) -> oldVal + "," + newVal);
        return this;
    }

    public String[] toArgs() {
        return properties.entrySet().stream()
                .map(entry -> "--" + entry.getKey() + "=" + entry.getValue())
                .toArray(String[]::new);
    }
}
