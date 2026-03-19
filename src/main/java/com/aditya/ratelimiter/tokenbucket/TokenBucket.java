package com.aditya.ratelimiter.tokenbucket;

import java.util.concurrent.locks.ReentrantLock;

/**
 * used lock to make refill() + check + consume atomic.
 *
 * making capacity and refillTokenPerSec final is a good practise here because they are configuration, not changing state.
 * final makes intent explicit, prevents accidental reassignment, and simplifies reasoning in concurrent code.
 *
 * so whenever someone is interacting with the bucket, it has to compute how many tokens are there and update the state.
 * there's no separate thread who is doing this refill() stuff, only that thread is doing which is holding the lock, so have to call function again and again whenever interacting with the bucket.
 */
public class TokenBucket {
    private final long capacity;
    private final double refillTokenPerSec;
    private double currentTokens;
    private long lastRefillTimestampNanos;
    private final ReentrantLock lock = new ReentrantLock(); // why lock?

    /**
     * @param capacity max burst size (tokens)
     * @param refillTokensPerSec tokens added per second
     */
    public TokenBucket(long capacity, double refillTokensPerSec) {
        if (capacity <= 0 || refillTokensPerSec <= 0) {
            throw new IllegalArgumentException("capacity and refill rate must be > 0");
        }
        this.capacity = capacity;
        this.refillTokenPerSec = refillTokensPerSec;
        this.currentTokens = capacity; // start full
        this.lastRefillTimestampNanos = System.nanoTime();
    }

    /** Try to consume `tokens`. Returns true if allowed, false otherwise. */
    public boolean tryConsume(long tokens) {
        if (tokens <= 0) return true; // this test case has to be handled otherwise it will pollute the below code in the function.
        lock.lock(); // why lock has been used? okayy so that only single thread can consume it, and then other.
        try {
            refill(); // as tokens are being added every second, so putting this method call everywhere.
            if (currentTokens >= tokens) {
                currentTokens -= tokens;
                return true;
            } else {
                return false;
            }
        } finally {
            lock.unlock();
        }
    }

    /** Refill tokens based on elapsed time */
    private void refill() {
        long now = System.nanoTime();
        long elapsedNanos = now - lastRefillTimestampNanos;
        if (elapsedNanos <= 0) return;
        double tokensToAdd = (elapsedNanos/ 1_000_000_000.0) * refillTokenPerSec;

        if (tokensToAdd > 0) {
            currentTokens = Math.min(capacity, currentTokens + tokensToAdd);
            lastRefillTimestampNanos = now;
        }
    }

    /** For monitoring / tests */
    public double getAvailableTokens() {
        lock.lock(); // again only one thread can see that otherwise there gonna be race conditions.
        try {
            refill();
            return currentTokens;
        } finally {
            lock.unlock();
        }
    }

}
