package com.detornium.binss.serializers.functions;

import com.detornium.binss.io.BinaryOutputStream;

import java.io.IOException;

@FunctionalInterface
public interface SimpleWriteFunction<T> {
    void write(BinaryOutputStream os, T obj) throws IOException;
}
