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
 * Indicates that the annotated field or type should act as a reference placeholder for other fields during
 * serialization or deserialization.
 * <p>
 * The {@code RefPlaceholder} annotation is used to mark a field whose value can be referenced elsewhere
 * in the serialization process.
 * When applied, the value is provided to the serialization context and can be used by other fields or serializers
 * that require dynamic values, such as lengths or offsets. The annotation supports two types:
 * <ul>
 *   <li>{@link Type#VALUE} &mdash; The field's value is provided directly to the context.</li>
 *   <li>{@link Type#REFERENCE} &mdash; The field acts as a deferred reference, allowing its value to be resolved
 *   and written later.</li>
 * </ul>
 * </p>
 *
 * <p>
 * <b>Usage Example:</b>
 * <pre>
 * {@code
 * @RefPlaceholder("length")
 * @NumberType(Type.UNSIGNED_SHORT)
 * private int length;
 *
 * @RawData(lengthRef = "length")
 * private byte[] rawData;
 * }
 * </pre>
 * </p>
 *
 * <p>
 * <b>Implementation:</b>
 * <ul>
 *   <li>The {@link com.detornium.binss.serializers.RefSerializer} class handles fields annotated with
 *   {@code RefPlaceholder}, providing their values to the serialization context and supporting deferred writing
 *   for references.</li>
 * </ul>
 * </p>
 *
 * @see com.detornium.binss.serializers.RefSerializer
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE_USE)
public @interface RefPlaceholder {
    String value();

    Type type() default Type.REFERENCE;

    enum Type {
        REFERENCE,
        VALUE
    }
}
