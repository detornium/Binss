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

import com.detornium.binss.serializers.NullTerminatedStringSerializer;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Specifies that a string field should be serialized and deserialized as a null-terminated string.
 * <p>
 * The {@code value} parameter defines the maximum length of the string in bytes (including the null terminator).
 * If the string is shorter than the specified length, the remaining bytes are padded as needed.
 * </p>
 *
 * <pre>
 * Example usage:
 * &#64;NullTerminatedStringType(32)
 * private String name;
 * </pre>
 *
 * The annotation delegates serialization logic to {@link com.detornium.binss.serializers.NullTerminatedStringSerializer}.
 *
 * @see com.detornium.binss.serializers.NullTerminatedStringSerializer
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE_USE)
@SerializedBy(NullTerminatedStringSerializer.class)
public @interface NullTerminatedStringType {

    /**
     * The maximum length of the string in bytes, including the null terminator.
     * Must be greater than 0.
     */
    int value();
}
