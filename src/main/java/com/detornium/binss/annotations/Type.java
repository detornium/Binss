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

package com.detornium.binss.annotations;

/**
 * Enumerates supported binary data types for serialization and deserialization.
 * <p>
 * The {@code Type} enum defines various numeric and string representations used throughout
 * the serialization library. It can be referenced by annotations and serializers to specify
 * how fields or values should be encoded in binary form.
 * </p>
 * <p>
 * This enum is commonly used in annotations such as {@link com.detornium.binss.annotations.NumberType},
 * but may also be referenced by other components or custom serializers to define binary data layout.
 * </p>
 */
public enum Type {
    /**
     * 8-bit signed integer.
     * Range: -128 to 127.
     */
    SIGNED_BYTE,
    /**
     * 8-bit unsigned integer.
     * Range: 0 to 255.
     */
    UNSIGNED_BYTE,
    /**
     * 16-bit signed integer.
     * Range: -32,768 to 32,767.
     */
    SIGNED_SHORT,
    /**
     * 16-bit unsigned integer.
     * Range: 0 to 65,535.
     */
    UNSIGNED_SHORT,
    /**
     * 32-bit signed integer.
     * Range: -2,147,483,648 to 2,147,483,647.
     */
    SIGNED_INT,
    /**
     * 32-bit unsigned integer.
     * Range: 0 to 4,294,967,295.
     */
    UNSIGNED_INT,
    /**
     * 64-bit signed integer.
     * Range: -9,223,372,036,854,775,808 to 9,223,372,036,854,775,807.
     */
    SIGNED_LONG,
    /**
     * 32-bit IEEE 754 floating point.
     * Precision: Approximately 7 decimal digits.
     */
    FLOAT,
    /**
     * 64-bit IEEE 754 floating point.
     * Precision: Approximately 15 decimal digits.
     */
    DOUBLE,
    /**
     * String representation of a number.
     */
    STRING
}
