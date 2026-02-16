package com.fanout.transform;

import com.fanout.model.Record;

public class XmlTransformer implements RecordTransformer {
    @Override
    public String getName() { return "xml"; }

    @Override
    public Object transform(Record r) {
        return "<record><id>" + r.id() + "</id><name>" + r.name() + "</name></record>";
    }
}