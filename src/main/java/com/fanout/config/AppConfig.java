package com.fanout.config;

import java.util.List;

public record AppConfig(
        InputConfig input,
        List<SinkConfig> sinks
) {}