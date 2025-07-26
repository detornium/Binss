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

import com.detornium.binss.*;
import com.detornium.binss.io.BinaryInputStream;
import com.detornium.binss.io.BinaryOutputStream;

import java.io.IOException;
import java.lang.annotation.Annotation;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public abstract class AbstractDelegateSerializer<T> extends AbstractSerializer<T> {
    private final Serializer<T> delegate;

    protected AbstractDelegateSerializer(BinssContext context, AnnotatedClass<T> annotatedClass, Class<? extends Annotation> handledAnnotationClass) {
        super(annotatedClass.getType());

        List<Annotation> annotations = annotatedClass.getAnnotations().stream()
                .filter(Predicate.not(handledAnnotationClass::isInstance)).collect(Collectors.toList());

        AnnotatedClass<T> delegateAnnotatedClass = new AnnotatedClass<>(annotatedClass.getType(), annotations, annotatedClass.getElementsClasses());

        delegate = context.getSerializerProvider().provide(delegateAnnotatedClass);
    }

    @Override
    public T read(DeserializationContext context, BinaryInputStream is) throws IOException {
        return delegate.read(context, is);
    }

    @Override
    public void write(SerializationContext context, BinaryOutputStream os, T obj) throws IOException {
        delegate.write(context, os, obj);
    }

}
