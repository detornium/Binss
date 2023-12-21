package com.detornium.binss;

import com.detornium.binss.io.BinaryInputStream;
import com.detornium.binss.io.BinaryOutputStream;

import java.io.IOException;

public interface BatchSerializer<BT, T> extends Serializer<T> {
    BT batchRead(DeserializationContext context, BinaryInputStream is, int count) throws IOException;

    void batchWrite(SerializationContext context, BinaryOutputStream os, BT obj) throws IOException;
}
