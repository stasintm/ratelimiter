package ru.testcompany.ratelimiter;

public record ClientConfig(
        String clientId,
        long maxRequests,
        long windowMs,
        Tier tier
) {
}
