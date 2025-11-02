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
 * Specifies how an enum type should be serialized and deserialized in binary form.
 * <p>
 * The {@code EnumType} annotation allows configuration of the binary representation
 * of enum values, including the underlying type, value retrieval strategy, and
 * optional custom methods for value extraction and lookup.
 * </p>
 *
 * <pre>
 * Example usage:
 * {@code
 * @EnumType(value = Type.SIGNED_INT, valueRetrieval = EnumType.ValueRetrieval.LOOKUP,  lookupMethod = "lookup")
 * private TestEnum myEnum;
 * }
 * </pre>
 *
 * The annotation delegates serialization logic to {@link com.detornium.binss.serializers.EnumSerializer}.
 *
 * @see com.detornium.binss.serializers.EnumSerializer
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE_USE)
@SerializedBy(com.detornium.binss.serializers.EnumSerializer.class)
public @interface EnumType {

    /**
     * The binary type used for serialization (e.g., SIGNED_INT, STRING).
     */
    Type value();

    /**
     * The maximum length in bytes for string representations (if applicable).
     * Defaults to 0 (not used for numeric types).
     */
    int length() default 0;

    /**
     * Strategy for retrieving the enum value to serialize.
     */
    ValueRetrieval valueRetrieval() default ValueRetrieval.ORDINAL;

    /**
     * Name of the method used to retrieve the value from the enum instance.
     * Used when {@link ValueRetrieval#LOOKUP} is selected.
     */
    String valueRetrievalMethod() default "";

    /**
     * Name of the static method used to look up an enum instance from a value.
     * Used when {@link ValueRetrieval#LOOKUP} is selected.
     */
    String lookupMethod() default "";

    /**
     * Enum for selecting the value retrieval strategy.
     */
    enum ValueRetrieval {
        ORDINAL, NAME, LOOKUP
    }

    /**
     * Marks a field or method as the value provider for enum serialization.
     */
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.FIELD, ElementType.METHOD})
    @interface Value {
    }

    /**
     * Marks a static method as the lookup provider for deserialization.
     */
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.METHOD})
    @interface Lookup {
    }
}
