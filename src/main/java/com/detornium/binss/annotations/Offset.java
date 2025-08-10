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

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Specifies a field or element offset for binary serialization and deserialization,
 * relative to the start of the stream.
 * <p>
 * The {@code Offset} annotation indicates that the annotated field's value
 * should be read from or written to a specific offset in the binary stream,
 * measured from the beginning of the stream. The offset can be specified as a constant
 * value using {@code value}, or as a reference to placeholder using {@code ref}.
 * </p>
 *
 * <pre>
 * Example usage:
 * {@code
 * // Reads or writes 'text' at offset 128 from the start of the stream
 * @Offset(value = 128)
 * private String text;
 *
 * // Uses the value of 'textOffset' as the absolute offset from the stream start
 * @Offset(ref = "textOffset")
 * private String text;
 * }
 * </pre>
 *
 * <ul>
 *   <li>{@code value} &mdash; Absolute offset from the start of the stream (default is 0).</li>
 *   <li>{@code ref} &mdash; Name of the reference placeholder that provides the absolute offset value.</li>
 * </ul>
 *
 * @see com.detornium.binss.annotations.RefPlaceholder
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE_USE)
public @interface Offset {

    /**
     * Absolute offset value from the start of the stream.
     * If not specified, the default value is 0.
     * This value is used when the {@code ref} is not provided.
     */
    int value() default 0;

    /**
     * Reference to placeholder that contains the offset value.
     * If not specified, the offset will be treated as a constant value.
     */
    String ref();
}
