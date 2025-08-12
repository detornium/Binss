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

import com.detornium.binss.serializers.RawDataSerializer;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Specifies that the annotated array field should be serialized or deserialized as raw binary data.
 * <p>
 * The {@code RawData} annotation marks a field as a sequence of bytes to be read or written directly,
 * without additional structure or interpretation. The length of the array can be specified as a constant
 * using {@link #length()}, or dynamically via a reference to a placeholder using {@link #lengthRef()}.
 * If both properties are unset, the entire remaining input will be read until the end of the stream.
 * </p>
 *
 * <pre>
 * Example usage:
 * {@code
 * // Fixed-length raw data (100 bytes)
 * @RawData(length = 100)
 * private byte[] rawData;
 *
 * // Length determined by a placeholder 'length'
 * @RefPlaceholder("length")
 * @NumberType(Type.UNSIGNED_SHORT)
 * private int length;
 *
 * @RawData(lengthRef = "length")
 * private byte[] rawData;
 * }
 * </pre>
 *
 * <ul>
 *   <li>{@link #length()} &mdash; The fixed number of bytes to read or write (default is {@link #VALUE_NOT_SET}).</li>
 *   <li>{@link #lengthRef()} &mdash; The name of a placeholder that provides the length at runtime (default is {@link #NO_REFERENCE}).</li>
 * </ul>
 *
 * <b>Note:</b> If both {@link #length()} and {@link #lengthRef()} are unset, the entire remaining input will be read until the end of the stream.
 *
 * @see com.detornium.binss.serializers.RawDataSerializer
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE_USE)
@SerializedBy(RawDataSerializer.class)
public @interface RawData {

    /**
     * Constant indicating that the length is not set.
     */
    int VALUE_NOT_SET = -1;

    /**
     * Constant indicating that no reference is set.
     */
    String NO_REFERENCE = "";

    /**
     * The fixed number of bytes to read or write.
     *
     * @return the fixed length, or {@link #VALUE_NOT_SET} if not specified
     */
    int length() default VALUE_NOT_SET;

    /**
     * The name of a placeholder that provides the length at runtime.
     *
     * @return the placeholder name, or {@link #NO_REFERENCE} if not specified
     */
    String lengthRef() default NO_REFERENCE;
}
