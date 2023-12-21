package com.detornium.binss;

import com.detornium.binss.io.BinaryInputStream;
import com.detornium.binss.io.BinaryOutputStream;

import java.io.IOException;

public abstract class AbstractSerializer<T> implements Serializer<T> {

    private final Class<T> objectClass;

    public AbstractSerializer(Class<T> objectClass) {
        super();
        this.objectClass = objectClass;
    }

    @Override
    public Class<T> getObjectClass() {
        return objectClass;
    }

}
