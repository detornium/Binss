package com.detornium.binss.serializers.functions;

import com.detornium.binss.DeserializationContext;
import com.detornium.binss.io.BinaryInputStream;

import java.io.IOException;

@FunctionalInterface
public interface ReadFunction<T> {
    T read(DeserializationContext context, BinaryInputStream is) throws IOException;
}
