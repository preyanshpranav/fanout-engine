package com.fanout.metrics;

import java.util.List;

import com.fanout.sink.Sink;

public class MetricsCollector {
    private final List<Sink> sinks;
    private final long startTime;

    public MetricsCollector(List<Sink> sinks) {
        this.sinks = sinks;
        this.startTime = System.currentTimeMillis();
    }

    public void printStatus(long processed) {
        long elapsedSec = (System.currentTimeMillis() - startTime) / 1000;
        double throughput = elapsedSec > 0 ? processed / (double) elapsedSec : 0;

        System.out.printf("[STATUS %d sec] Processed: %d | Throughput: %.1f rec/s%n",
                elapsedSec, processed, throughput);

        sinks.forEach(sink ->
                System.out.printf("  %-10s success=%6d  fail=%4d%n",
                        sink.getName() + ":", sink.getSuccessCount(), sink.getFailureCount())
        );
        System.out.println("---");
    }
}