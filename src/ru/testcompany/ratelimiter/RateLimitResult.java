package ru.testcompany.ratelimiter;

public record RateLimitResult(
        boolean allowed,
        int remainingRequests,
        long retryAfterMs  // через сколько мс можно повторить, если отклонён
) {}
