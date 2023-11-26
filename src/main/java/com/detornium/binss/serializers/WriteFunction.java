package com.detornium.binss.serializers;

import com.detornium.binss.io.BinaryOutputStream;

import java.io.IOException;

@FunctionalInterface
interface WriteFunction<T> {
    void write(BinaryOutputStream os, T obj) throws IOException;
}
