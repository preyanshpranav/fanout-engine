package com.fanout.transform;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fanout.model.Record;

public class JsonTransformer implements RecordTransformer {
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public String getName() { return "json"; }

    @Override
    public Object transform(Record r) {
        try {
            return mapper.writeValueAsString(r);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}