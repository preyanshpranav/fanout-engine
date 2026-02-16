package com.fanout.transform;

public interface RecordTransformer {
    String getName();
    Object transform(Record record);  // returns transformed payload (String/byte[]/map/etc)
}