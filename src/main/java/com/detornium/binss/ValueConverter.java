package com.detornium.binss;

public interface ValueConverter<T, R> {
    R convert(T value);
}
