package com.fanout.sink;

import java.util.concurrent.BlockingQueue;

public interface Sink {
    String getName();
    void start(BlockingQueue<Object> queue);  // consumes from queue
    long getSuccessCount();
    long getFailureCount();
}