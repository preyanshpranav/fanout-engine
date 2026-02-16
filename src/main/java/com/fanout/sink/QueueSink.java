package com.fanout.sink;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicLong;

public class QueueSink implements Sink {
    private final String name;
    private final int rateLimitPerSec;
    private final AtomicLong success = new AtomicLong();
    private final AtomicLong failure = new AtomicLong();

    public QueueSink(String name, int rateLimitPerSec) {
        this.name = name;
        this.rateLimitPerSec = rateLimitPerSec;
    }

    @Override
    public String getName() { return name; }

    @Override
    public void start(BlockingQueue<Object> queue) {
        Thread.ofVirtual().name(name + "-consumer").start(() -> consume(queue));
    }

    private void consume(BlockingQueue<Object> queue) {
        long lastRefill = System.nanoTime();
        long tokens = rateLimitPerSec;

        while (!Thread.currentThread().isInterrupted()) {
            try {
                Object payload = queue.take();

                long now = System.nanoTime();
                long elapsed = now - lastRefill;
                long newTokens = elapsed * rateLimitPerSec / 1_000_000_000L;
                tokens = Math.min(rateLimitPerSec, tokens + newTokens);
                lastRefill = now;

                if (tokens > 0) {
                    tokens--;
                    // Simulate fast publish (very low latency)
                    if (Math.random() > 0.01) {
                        success.incrementAndGet();
                    } else {
                        failure.incrementAndGet();
                    }
                } else {
                    Thread.sleep(5);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    @Override public long getSuccessCount() { return success.get(); }
    @Override public long getFailureCount() { return failure.get(); }
}