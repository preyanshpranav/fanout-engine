package com.fanout.transform;

import com.fanout.model.Record;

public class ProtobufTransformer implements RecordTransformer {
    @Override
    public String getName() {
        return "protobuf";
    }

    @Override
    public Object transform(Record record) {
        // Simulate Protobuf → return a byte[] that looks like serialized data
        String simulated = "proto:" + record.id() + "|" + record.name() + "|" + record.email();
        return simulated.getBytes();
    }
}