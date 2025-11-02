/*
 * Copyright 2025 Taras Semaniv
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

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
