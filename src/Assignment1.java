import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

class TokenBucket {
    private final long maxTokens;
    private final long refillRatePerMs;
    private final AtomicLong currentTokens;
    private final AtomicLong lastRefillTimestamp;

    public TokenBucket(long maxTokens, long refillRatePerHour) {
        this.maxTokens = maxTokens;
        this.refillRatePerMs = refillRatePerHour / (60 * 60 * 1000L);
        this.currentTokens = new AtomicLong(maxTokens);
        this.lastRefillTimestamp = new AtomicLong(System.currentTimeMillis());
    }

    public synchronized boolean allowRequest() {
        refill();
        if (currentTokens.get() > 0) {
            currentTokens.decrementAndGet();
            return true;
        }
        return false;
    }

    private void refill() {
        long now = System.currentTimeMillis();
        long last = lastRefillTimestamp.get();
        long delta = now - last;

        long tokensToAdd = delta * refillRatePerMs;

        if (tokensToAdd > 0) {
            long newValue = Math.min(maxTokens, currentTokens.get() + tokensToAdd);
            currentTokens.set(newValue);
            lastRefillTimestamp.set(now);
        }
    }

    public long getTokens() { return currentTokens.get(); }
    public long getResetTime() { return (lastRefillTimestamp.get() + (60 * 60 * 1000L)) / 1000L; }
}

class RateLimiter {
    private final ConcurrentHashMap<String, TokenBucket> clients = new ConcurrentHashMap<>();
    private final long LIMIT = 1000;

    public String checkRateLimit(String clientId) {
        TokenBucket bucket = clients.computeIfAbsent(clientId, k -> new TokenBucket(LIMIT, LIMIT));

        if (bucket.allowRequest()) {
            return "Allowed (" + bucket.getTokens() + " requests remaining)";
        } else {
            return "Denied (0 requests remaining, retry after " + bucket.getResetTime() + "s)";
        }
    }
}

public class Assignment1 {
    public static void main(String[] args) {
        RateLimiter limiter = new RateLimiter();

        System.out.println(limiter.checkRateLimit("client_1"));
        System.out.println(limiter.checkRateLimit("client_1"));

        for(int i=0; i<1000; i++) limiter.checkRateLimit("client_2");
        System.out.println(limiter.checkRateLimit("client_2"));
    }
}
