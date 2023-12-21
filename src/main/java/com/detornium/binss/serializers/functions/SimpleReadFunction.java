package com.detornium.binss.serializers.functions;

import com.detornium.binss.io.BinaryInputStream;

import java.io.IOException;

@FunctionalInterface
public interface SimpleReadFunction<T> {
    T read(BinaryInputStream is) throws IOException;
}
