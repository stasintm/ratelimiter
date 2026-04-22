import ru.testcompany.ratelimiter.*;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) throws InterruptedException {
        RateLimiter rateLimiter = new SlidingWindowRateLimiter(
                new RateLimitConfig(3, 100, 0));
        writeRateLimiterResult(rateLimiter.tryAcquire("1"));
        writeRateLimiterResult(rateLimiter.tryAcquire("1"));
        Thread.sleep(50);
        writeRateLimiterResult(rateLimiter.tryAcquire("1"));
        writeRateLimiterResult(rateLimiter.tryAcquire("1"));
        Thread.sleep(50);
        writeRateLimiterResult(rateLimiter.tryAcquire("1"));
        System.out.println();

        rateLimiter = new TokenBucketRateLimiter(
                new RateLimitConfig(5, 100, 3));
        writeRateLimiterResult(rateLimiter.tryAcquire("1"));
        writeRateLimiterResult(rateLimiter.tryAcquire("1"));
        writeRateLimiterResult(rateLimiter.tryAcquire("1"));
        writeRateLimiterResult(rateLimiter.tryAcquire("1"));
        writeRateLimiterResult(rateLimiter.tryAcquire("1"));
        writeRateLimiterResult(rateLimiter.tryAcquire("1"));
        Thread.sleep(100);
        writeRateLimiterResult(rateLimiter.tryAcquire("1"));
        ((TokenBucketRateLimiter)rateLimiter).close();
    }

    private static void writeRateLimiterResult(RateLimitResult result) {
        System.out.printf("Allowed: %s,  remainingRequests: %d, retryAfterMs: %d%n", result.allowed(),
                result.remainingRequests(), result.retryAfterMs());
    }
}