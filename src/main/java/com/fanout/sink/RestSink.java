package com.fanout.sink;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicLong;

public class RestSink implements Sink {
    private final String name;
    private final int rateLimitPerSec;
    private final AtomicLong success = new AtomicLong();
    private final AtomicLong failure = new AtomicLong();

    public RestSink(String name, int rateLimitPerSec) {
        this.name = name;
        this.rateLimitPerSec = rateLimitPerSec;
    }

    @Override
    public String getName() { return name; }

    @Override
    public void start(BlockingQueue<Object> queue) {
        Thread.ofVirtual().name(name + "-consumer").start(() -> {
            long lastRefill = System.nanoTime();
            long tokens = rateLimitPerSec;

            while (true) {
                try {
                    Object payload = queue.take();  // blocks if empty

                    // Simple token bucket
                    long now = System.nanoTime();
                    long elapsed = now - lastRefill;
                    long newTokens = elapsed * rateLimitPerSec / 1_000_000_000L;
                    tokens = Math.min(rateLimitPerSec, tokens + newTokens);
                    lastRefill = now;

                    if (tokens > 0) {
                        tokens--;
                        // Simulate REST POST (random success/fail)
                        if (Math.random() > 0.05) {  // 5% fail rate
                            success.incrementAndGet();
                        } else {
                            failure.incrementAndGet();
                        }
                        Thread.sleep(2);  // simulate network
                    } else {
                        Thread.sleep(10);  // wait for tokens
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
    }

    @Override public long getSuccessCount() { return success.get(); }
    @Override public long getFailureCount() { return failure.get(); }
}