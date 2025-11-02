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
 * Specifies that the annotated field or element is dynamically typed based on runtime conditions.
 * <p>
 * The {@code DynamicType} annotation allows selecting the actual type to use for serialization
 * or deserialization depending on one or more conditions. Each {@link Selector} defines a condition
 * and the corresponding type to use if the condition is satisfied.
 * </p>
 *
 * <pre>
 * Example usage:
 * {@code
 * @DynamicType({
 *     @DynamicType.Selector(condition = @Condition("type == 'A'"), type = AType.class),
 *     @DynamicType.Selector(condition = @Condition("type == 'B'"), type = BType.class)
 * })
 * private Object data;
 * }
 * </pre>
 *
 * <ul>
 *   <li>{@code value} &mdash; An array of {@link Selector} elements, each specifying a condition and a target type.</li>
 * </ul>
 *
 * <b>Note:</b> The first matching condition determines the type used. If no condition matches, a {@code SerializationException} is thrown.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE_USE)
public @interface DynamicType {
    /**
     * An array of {@link Selector} elements that define the conditions and types.
     */
    Selector[] value();

    /**
     * Represents a condition and the type to use if the condition is satisfied.
     */
    @interface Selector {
        Condition condition();

        Class<?> type();
    }
}
