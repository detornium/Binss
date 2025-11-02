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
 * Specifies the concrete implementation class to use for a type usage.
 * <p>
 * This annotation can be applied to type uses, such as generic type parameters or fields,
 * to indicate which implementation should be used during serialization and deserialization.
 * For example, it allows specifying that a {@code Set} field should be implemented as an {@code EnumSet}:
 * </p>
 *
 * <pre>
 * &#64;ImplementedBy(EnumSet.class)
 * Set<&#64;EnumType ( Type.SIGNED_BYTE ) TestEnum> testEnumSet;
 * </pre>
 *
 * <p>
 * The framework will instantiate the specified implementation class when processing the annotated type.
 * </p>
 *
 * @see com.detornium.binss.serializers.ImplementedBySerializer
 * @since 2025
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE_USE)
public @interface ImplementedBy {
    /**
     * The concrete implementation class to use for the annotated type usage.
     *
     * @return the implementation class
     */
    Class<?> value();
}
