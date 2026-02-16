package com.fanout.pipeline;

import com.fanout.config.AppConfig;
import com.fanout.ingestion.CsvRecordReader;
import com.fanout.model.Record;
import com.fanout.sink.Sink;
import com.fanout.transform.RecordTransformer;
import com.fanout.metrics.MetricsCollector;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

public class FanoutPipeline {
    private final AppConfig config;
    private final List<Sink> sinks = new ArrayList<>();
    private final AtomicLong processed = new AtomicLong();
    private final long startTime = System.currentTimeMillis();

    public FanoutPipeline(AppConfig config) {
        this.config = config;
    }

    public void run() throws Exception {
        // Initialize sinks
        config.sinks().forEach(s -> {
            Sink sink = switch (s.type()) {
                case "rest" -> new RestSink(s.name(), s.rateLimitPerSec());
                case "grpc" -> new GrpcSink(s.name(), s.rateLimitPerSec());
                case "queue" -> new QueueSink(s.name(), s.rateLimitPerSec());
                case "db"    -> new DbSink(s.name(), s.rateLimitPerSec());
                default -> throw new IllegalArgumentException("Unknown sink: " + s.type());
            };
            sinks.add(sink);
        });

        // One queue per sink for backpressure isolation
        List<BlockingQueue<Object>> queues = new ArrayList<>();
        sinks.forEach(sink -> {
            BlockingQueue<Object> q = new ArrayBlockingQueue<>(config.sinks().stream()
                    .filter(c -> c.name().equals(sink.getName())).findFirst().get().queueCapacity());
            queues.add(q);
            sink.start(q);
        });

        // Metrics printer
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(() -> {
            long elapsedSec = (System.currentTimeMillis() - startTime) / 1000;
            double throughput = elapsedSec > 0 ? processed.get() / (double) elapsedSec : 0;
            System.out.printf("[STATUS] Processed: %d | Throughput: %.2f rec/s%n", processed.get(), throughput);
            sinks.forEach(s -> System.out.printf("  %s: success=%d fail=%d%n", s.getName(), s.getSuccessCount(), s.getFailureCount()));
        }, 5, 5, TimeUnit.SECONDS);

        // Streaming reader + fan-out
        try (var reader = new CsvRecordReader(config.input().file())) {
            reader.streamRecords().forEach(record -> {
                processed.incrementAndGet();
                // Fan-out to all sinks (transform per sink if needed)
                for (int i = 0; i < sinks.size(); i++) {
                    Sink sink = sinks.get(i);
                    BlockingQueue<Object> queue = queues.get(i);
                    // Simulate different transform per sink
                    Object payload = new JsonTransformer().transform(record);  // or choose based on sink
                    try {
                        queue.put(payload);  // blocks if queue full → backpressure
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            });
        }

        // Wait for queues to drain (simple shutdown)
        Thread.sleep(5000);  // give time to process remaining
        scheduler.shutdown();
        System.out.println("Pipeline completed.");
    }
}