package com.detornium.binss.serializers.functions;

import com.detornium.binss.DeserializationContext;
import com.detornium.binss.io.BinaryInputStream;

import java.io.IOException;

@FunctionalInterface
public interface SimpleBatchReadFunction<T> {
    T read(BinaryInputStream is, int count) throws IOException;
}
