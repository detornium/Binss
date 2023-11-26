package com.detornium.binss.util;

import java.util.function.Supplier;

public class Ref<T> {
    private T value;

    /**
     * Creates a new Ref with null value.
     */
    public Ref() {
    }

    /**
     * Creates a new Ref with the specified value.
     *
     * @param value - value
     */
    public Ref(T value) {
        this.value = value;
    }

    /**
     * Returns value.
     *
     * @return - value
     */
    public T get() {
        return value;
    }

    /**
     * If value is null, calls supplier and sets value to the result.
     *
     * @param supplier - supplier to call if value is null
     * @return - value
     */
    public T get(Supplier<T> supplier) {
        if (value == null) {
            value = supplier.get();
        }

        return value;
    }

    /**
     * Sets value.
     *
     * @param value - value
     */
    public void set(T value) {
        this.value = value;
    }
}
