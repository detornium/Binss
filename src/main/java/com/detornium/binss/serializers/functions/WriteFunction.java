package com.detornium.binss.serializers.functions;

import com.detornium.binss.SerializationContext;
import com.detornium.binss.io.BinaryOutputStream;

import java.io.IOException;

@FunctionalInterface
public interface WriteFunction<T> {
    void write(SerializationContext context, BinaryOutputStream os, T obj) throws IOException;
}
