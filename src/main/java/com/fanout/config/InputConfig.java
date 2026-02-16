package com.fanout.config;

public record InputConfig(
        String file,
        String format,
        int batchSize
) {}