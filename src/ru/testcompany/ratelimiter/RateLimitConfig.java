package ru.testcompany.ratelimiter;

public record RateLimitConfig(
        int maxRequests,
        long windowMs,
        int tokensAmount
) {
}
