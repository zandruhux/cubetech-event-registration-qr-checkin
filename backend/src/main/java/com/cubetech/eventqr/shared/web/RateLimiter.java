package com.cubetech.eventqr.shared.web;

import java.time.Clock;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Allows each key (for example a client IP address) a fixed number of requests per time window.
 * Counts live in memory, which is enough for a single server instance.
 */
public class RateLimiter {

    private static final int CLEAN_UP_WHEN_LARGER_THAN = 10_000;

    private final Clock clock;
    private final int maxRequests;
    private final long windowMillis;
    private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();

    public RateLimiter(Clock clock, int maxRequests, Duration window) {
        this.clock = clock;
        this.maxRequests = maxRequests;
        this.windowMillis = window.toMillis();
    }

    /** Counts one request for the key. Returns false when the key has used up its requests for this window. */
    public boolean tryAcquire(String key) {
        long now = clock.millis();
        if (windows.size() > CLEAN_UP_WHEN_LARGER_THAN) {
            windows.values().removeIf(window -> now - window.start >= windowMillis);
        }

        boolean[] allowed = new boolean[1];
        windows.compute(key, (k, window) -> {
            if (window == null || now - window.start >= windowMillis) {
                window = new Window(now);
            }
            window.count++;
            allowed[0] = window.count <= maxRequests;
            return window;
        });
        return allowed[0];
    }

    private static final class Window {
        final long start;
        int count;

        Window(long start) {
            this.start = start;
        }
    }
}
