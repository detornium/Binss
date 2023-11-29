package com.detornium.binss.providers;

public interface ValueConverter<T, R> {
    R convert(T value);
}
