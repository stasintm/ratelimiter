package ru.testcompany.ratelimiter;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClientConfigStorage {
    private final Map<String, ClientConfig> cache = new ConcurrentHashMap<>();

    public void put(ClientConfig clientConfig) {
        cache.put(clientConfig.clientId(), clientConfig);
    }

    public ClientConfig get(String clientId) {
        var clientConfig = cache.get(clientId);
        if (clientConfig == null) {
            throw new IllegalArgumentException("Unknown client");
        }
        return clientConfig;
    }
}
