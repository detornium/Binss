package com.detornium.binss.serializers;

import com.detornium.binss.DeserializationContext;
import com.detornium.binss.io.BinaryInputStream;

import java.io.IOException;

@FunctionalInterface
interface ReadFunction<T> {
    T read(DeserializationContext context, BinaryInputStream is) throws IOException;
}
