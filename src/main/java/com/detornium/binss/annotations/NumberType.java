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

import com.detornium.binss.serializers.NumberSerializer;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Specifies the binary serialization type for a numeric field.
 * <p>
 * This annotation is used to indicate how a field should be serialized or deserialized
 * in binary form, using the specified {@link Type}. For string type, the {@code length}
 * parameter is mandatory and defines the maximum length of the string in bytes.
 * </p>
 *
 * <pre>
 * Example usage:
 * {@code
 * @NumberType(value = Type.SIGNED_INT)
 * private int myInt;
 *
 * @NumberType(value = Type.STRING, length = 16)
 * private int myIntString;
 * }
 * </pre>
 *
 * The annotation delegates serialization logic to {@link com.detornium.binss.serializers.NumberSerializer}.
 *
 * @see Type
 * @see com.detornium.binss.serializers.NumberSerializer
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE_USE)
@SerializedBy(NumberSerializer.class)
public @interface NumberType {

    /**
     * The numeric representation type.
     */
    Type value();

    /**
     * The length of the string in bytes for string number representation.
     * This parameter is mandatory for string representation and must be greater than 0.
     */
    int length() default -1;
}
