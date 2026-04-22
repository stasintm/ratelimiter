package ru.testcompany.ratelimiter;

import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class TokenBucketRateLimiter implements RateLimiter {

    private final RateLimitConfig config;

    private final Map<String, AtomicInteger> tokens = new ConcurrentHashMap<>();

    private final ScheduledExecutorService executor;

    private volatile long lastRecalc;

    public TokenBucketRateLimiter(RateLimitConfig config) {
        this.config = config;
        executor = Executors.newSingleThreadScheduledExecutor();
        lastRecalc = System.currentTimeMillis();
        executor.scheduleAtFixedRate(
                () -> {
                    tokens.values().forEach(t -> t.updateAndGet(v -> Math.min(v + config.tokensAmount(),
                        config.maxRequests())));
                    lastRecalc = System.currentTimeMillis();
                },
                0,
                config.windowMs(),
                TimeUnit.MILLISECONDS);
    }


    @Override
    public RateLimitResult tryAcquire(String clientId) {
        if (!tokens.containsKey(clientId)) {
            tokens.put(clientId, new AtomicInteger(config.maxRequests()));
        }
        var curTimestamp = System.currentTimeMillis();
        var counter = tokens.get(clientId);
        var tokensAmount = counter.getAndUpdate(v -> v > 0 ? v - 1 : 0);
        if (tokensAmount == 0) {
            return new RateLimitResult(false, 0, lastRecalc + config.windowMs() - curTimestamp);
        } else {
            return new RateLimitResult(true, tokensAmount - 1, 0);
        }
    }

    public void close() {
        if (executor != null && !executor.isShutdown()) {
            executor.shutdown();
        }
    }
}
