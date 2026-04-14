package com.github.ivanbakurevich.progressive.swagger.aggregator.service;

import com.github.ivanbakurevich.progressive.swagger.aggregator.model.OpenApiData;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OpenApiStorageService {

    // TODO in memory -> redis
    private final Map<String, OpenApiData> storageCache = new ConcurrentHashMap<>();

    public OpenApiData put(String serviceId, String json, String instanceId, String eTag) {
        OpenApiData entry = new OpenApiData(json, LocalDateTime.now(), instanceId, eTag);
        storageCache.put(serviceId, entry);
        return entry;
    }

    public Optional<OpenApiData> get(String serviceId) {
        return Optional.ofNullable(storageCache.get(serviceId));
    }

    public Set<String> getAllServiceIds() {
        return storageCache.keySet();
    }

    public void remove(String serviceId) {
        storageCache.remove(serviceId);
    }

    public Optional<OpenApiData> updateAfterSync(String serviceId, String instanceId) {
        return Optional.ofNullable(storageCache.computeIfPresent(serviceId, (id, cachedEntry) ->
                new OpenApiData(
                        cachedEntry.openApiRawJson(),
                        LocalDateTime.now(),
                        instanceId,
                        cachedEntry.eTag()
                )
        ));
    }
}
