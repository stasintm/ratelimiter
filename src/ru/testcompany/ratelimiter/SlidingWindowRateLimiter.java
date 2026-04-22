package ru.testcompany.ratelimiter;

import java.util.Deque;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class SlidingWindowRateLimiter implements RateLimiter {

    private final RateLimitConfig config;

    record ClientSlidingWindowConfig (
            Queue<Long> timestamps,
            Lock lock
    ) {
    }

    private Map<String, ClientSlidingWindowConfig> clientConfigCache = new ConcurrentHashMap<>();

    public SlidingWindowRateLimiter(RateLimitConfig config) {
        this.config = config;

    }

    @Override
    public RateLimitResult tryAcquire(String clientId) {
        if (!clientConfigCache.containsKey(clientId)) {
            clientConfigCache.put(clientId, new ClientSlidingWindowConfig(
                    new ConcurrentLinkedDeque<>(),
                    new ReentrantLock(true)
            ));
        }
        var lock = clientConfigCache.get(clientId).lock();
        lock.lock();
        try {
            var curTimestamp = System.nanoTime();
            var queue = clientConfigCache.get(clientId).timestamps();
            while (!queue.isEmpty() && queue.peek() < curTimestamp - config.windowMs() * 1_000_000) {
                queue.poll();
            }

            if (queue.size() >= config.maxRequests()) {
                return new RateLimitResult(false, 0,
                        (long)(queue.peek() - curTimestamp) / 1_000_000 + config.windowMs());
            } else {
                queue.offer(curTimestamp);
                return new RateLimitResult(true, config.maxRequests() - queue.size(), 0);
            }
        } finally {
            lock.unlock();
        }

    }
}
