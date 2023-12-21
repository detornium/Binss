package com.detornium.binss;

import com.detornium.binss.io.BinaryInputStream;
import com.detornium.binss.io.BinaryOutputStream;

import java.io.IOException;

public interface Serializer<T> {
    T read(DeserializationContext context, BinaryInputStream is) throws IOException;

    void write(SerializationContext context, BinaryOutputStream os, T obj) throws IOException;

    Class<T> getObjectClass();
}
