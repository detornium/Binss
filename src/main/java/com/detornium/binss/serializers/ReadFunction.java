package com.detornium.binss.serializers;

import com.detornium.binss.io.BinaryInputStream;

import java.io.IOException;

@FunctionalInterface
interface ReadFunction<T> {
    T read(BinaryInputStream is) throws IOException;
}
