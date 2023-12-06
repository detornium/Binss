package com.detornium.binss;

import com.detornium.binss.io.BinaryInputStream;
import com.detornium.binss.io.BinaryOutputStream;

import java.io.IOException;

public abstract class Serializer<T> {

    private final Class<T> objectClass;

    public Serializer(Class<T> objectClass) {
        super();
        this.objectClass = objectClass;
    }

    public abstract T read(DeserializationContext context, BinaryInputStream is) throws IOException;

    public abstract void write(SerializationContext context, BinaryOutputStream os, T obj) throws IOException;

    protected Class<T> getObjectClass() {
        return objectClass;
    }

}
