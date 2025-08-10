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
 * Specifies a condition that must be satisfied for a field or element to be serialized or deserialized.
 * <p>
 * The {@code Condition} annotation allows conditional inclusion of fields based on an expression
 * evaluated at runtime. If the condition evaluates to {@code true}, the annotated field is processed;
 * otherwise, it is skipped.
 * </p>
 *
 * <pre>
 * Example usage:
 *
 * {@code @Condition("version >= 1") }
 * {@code private String name;}
 * </pre>
 *
 * <ul>
 *   <li>{@code value} &mdash; A boolean expression referencing placeholders in the current context.</li>
 * </ul>
 *
 * <b>Note:</b> The expression must evaluate to a boolean value. If it does not, a {@code SerializationException} is thrown.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE_USE)
public @interface Condition {

    /**
     * The boolean expression that determines whether the annotated field should be processed.
     * The expression can reference placeholders in the current context.
     */
    String value();
}
