package com.detornium.binss.providers;

@FunctionalInterface
public interface ValueProvisionListener<T> {
    void accept(T obj);
}
