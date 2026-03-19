package com.aditya.ratelimiter.leakybucket;

import java.util.concurrent.locks.ReentrantLock;

public class LeakyBucket {
    private final long capacity;
    private final double drainUnitsPerSec; // leak rate
    private double currentLevel; // units currently in bucket
    private long lastLeakTimestampNanos;
    private final ReentrantLock lock = new ReentrantLock();

    /**
     * @param capacity bucket capacity (units)
     * @param drainUnitsPerSec leak/drain rate in units per second
     */
    public LeakyBucket(long capacity, double drainUnitsPerSec) {
        if (capacity <= 0 || drainUnitsPerSec <= 0) {
            throw new IllegalArgumentException("capacity and drain rate must be > 0");
        }
        this.capacity = capacity;
        this.drainUnitsPerSec = drainUnitsPerSec;
        this.currentLevel =0;
        this.lastLeakTimestampNanos = System.nanoTime();
    }

    /**
     * Try to add `units` to bucket (e.g., represent requests).
     * Returns true if added (i.e., allowed), false if would overflow (rejected).
     */
    public boolean tryAdd(long units) {
        if (units <=0) return true;
        lock.lock();
        try {
            leak(); // as it leaks every second, and we have to simulate it.
            if (currentLevel + units <= capacity) {
                currentLevel += units;
                return true;
            } else {
                return false; // drops the request if it becomes > capacity
            }
        } finally {
            lock.unlock();
        }
    }

    private void leak() {
        long now = System.nanoTime();
        long elapsed = now - lastLeakTimestampNanos;
        if (elapsed <= 0) return; // as we are adding per second!
        double leaked = (elapsed/1_000_000_000.0) * drainUnitsPerSec;

        if (leaked > 0) {
            currentLevel = Math.max(0, currentLevel - leaked); // made it leak!
            lastLeakTimestampNanos = now;
        }
    }

    public double getCurrentLevel() {
        lock.lock();
        try {
            leak();
            return currentLevel;
        } finally {
            lock.unlock();
        }
    }


}
