package com.fanout.config;

public record SinkConfig(
        String name,
        String type,
        int rateLimitPerSec,
        int queueCapacity
) {}