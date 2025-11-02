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

package com.detornium.binss.providers;

import com.detornium.binss.AnnotatedClass;
import com.detornium.binss.BinssContext;
import com.detornium.binss.SerializationException;
import com.detornium.binss.Serializer;
import com.detornium.binss.annotations.*;
import com.detornium.binss.serializers.*;

import java.lang.annotation.Annotation;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

public class SerializerProvider {
    private final BinssContext context;

    public SerializerProvider(BinssContext context) {
        this.context = context;
    }

    public <T> Serializer<T> provide(AnnotatedClass<T> annotatedClass) {
        Objects.requireNonNull(annotatedClass);

        Class<T> clazz = annotatedClass.getType();
        Class<?> serializerClass = null;

        if (annotatedClass.getAnnotationByClass(Condition.class).isPresent()) {
            serializerClass = ConditionalSerializer.class;
        } else if (annotatedClass.getAnnotationByClass(Offset.class).isPresent()) {
            serializerClass = OffsetSerializer.class;
        } else if (annotatedClass.getAnnotationByClass(RefPlaceholder.class).isPresent()) {
            serializerClass = RefSerializer.class;
        } else if (annotatedClass.getAnnotationByClass(DynamicType.class).isPresent()) {
            serializerClass = DynamicTypeSerializer.class;
        } else if (annotatedClass.getAnnotationByClass(ImplementedBy.class).isPresent()) {
            serializerClass = ImplementedBySerializer.class;
        } else {
            // searching for serializer annotation in given annotations
            Optional<Annotation> serializerAnnotation = annotatedClass.getAnnotationAnnotatedBy(SerializedBy.class);
            if (serializerAnnotation.isPresent()) {
                serializerClass = serializerAnnotation.get().annotationType().getAnnotation(SerializedBy.class).value();
            } else {
                serializerClass = annotatedClass.getAnnotationByClass(SerializedBy.class).map(SerializedBy::value).orElse(null);
            }

            // searching for serializer annotation in class annotations
            if (serializerClass == null) {
                serializerAnnotation = Stream.of(clazz.getAnnotations()).filter(a -> a.annotationType().isAnnotationPresent(SerializedBy.class)).findFirst();
                if (serializerAnnotation.isPresent()) {
                    serializerClass = serializerAnnotation.get().annotationType().getAnnotation(SerializedBy.class).value();
                } else {
                    serializerClass = Optional.ofNullable(clazz.getAnnotation(SerializedBy.class)).map(SerializedBy::value).orElse(null);
                }
            }

            if (serializerClass == null) {
                if (clazz.isArray()) {
                    serializerClass = ArraySerializer.class;
                } else if (Collection.class.isAssignableFrom(clazz)) {
                    serializerClass = CollectionSerializer.class;
                } else if (Map.class.isAssignableFrom(clazz)) {
                    serializerClass = MapSerializer.class;
                } else {
                    serializerClass = BeanSerializer.class;
                }
            }

        }

        return createSerializer(annotatedClass, (Class<Serializer<T>>) serializerClass);
    }

    private <T> Serializer<T> createSerializer(AnnotatedClass<T> annotatedClass, Class<Serializer<T>> serializerClass) {
        try {
            Constructor<Serializer<T>> constructor = serializerClass.getConstructor(BinssContext.class, AnnotatedClass.class);
            return constructor.newInstance(context, annotatedClass);
        } catch (NoSuchMethodException | InstantiationException | IllegalAccessException |
                 InvocationTargetException e) {
            throw new SerializationException("Unable to create serializer for class %s".formatted(annotatedClass.getType().getName()), e);
        }
    }
}
