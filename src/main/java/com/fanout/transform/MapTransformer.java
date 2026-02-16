package com.fanout.transform;

import com.fanout.model.Record;

import java.util.Map;

public class MapTransformer implements RecordTransformer {
    @Override
    public String getName() {
        return "map";
    }

    @Override
    public Object transform(Record record) {
        // Simulate Avro / CQL map
        return Map.of(
                "id", record.id(),
                "name", record.name(),
                "email", record.email(),
                "age", record.age(),
                "timestamp", System.currentTimeMillis()
        );
    }
}