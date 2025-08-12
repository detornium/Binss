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

package com.detornium.binss.serializers;

import com.detornium.binss.AnnotatedClass;
import com.detornium.binss.BinssContext;
import com.detornium.binss.annotations.ImplementedBy;

public class ImplementedBySerializer<T> extends AbstractDelegateSerializer<T> {

    public ImplementedBySerializer(BinssContext context, AnnotatedClass<T> annotatedClass) {
        super(context, substituteAnnotatedClass(annotatedClass), ImplementedBy.class);
    }

    @SuppressWarnings("unchecked")
    private static <T> AnnotatedClass<T> substituteAnnotatedClass(AnnotatedClass<T> annotatedClass) {
        ImplementedBy implementedBy = annotatedClass.getAnnotationByClass(ImplementedBy.class)
                .orElseThrow(() -> new RuntimeException("No ImplementedBy annotation found"));

        Class<?> implementedByClass = implementedBy.value();

        if (!annotatedClass.getType().isAssignableFrom(implementedByClass)) {
            throw new RuntimeException("Incompatible types %s and %s".formatted(implementedByClass, annotatedClass.getType()));
        }

        return new AnnotatedClass<>((Class<T>) implementedByClass, annotatedClass.getAnnotations(), annotatedClass.getElementsClasses());
    }
}
