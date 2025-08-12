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
import com.detornium.binss.annotations.Inheritance;
import com.detornium.binss.annotations.InheritanceType;
import com.detornium.binss.annotations.Order;
import com.detornium.binss.io.BinaryInputStream;
import com.detornium.binss.io.BinaryOutputStream;
import com.detornium.binss.providers.SerializerProvider;

import java.io.IOException;
import java.lang.reflect.*;
import java.util.*;

public class BeanSerializer<T> extends AbstractSerializer<T> {
    private final List<FieldSpec> fieldsSpecs;

    public BeanSerializer(BinssContext context, AnnotatedClass<T> annotatedClass) {
        super(annotatedClass.getType());

        fieldsSpecs = getFieldsSpecs(context.getSerializerProvider(), annotatedClass.getType());
    }

    private List<FieldSpec> getFieldsSpecs(SerializerProvider serializerProvider, Class<?> clazz) {
        Deque<Class<?>> classList = new LinkedList<>();
        for (Class<?> c = clazz; c != null; c = c.getSuperclass()) {
            classList.addFirst(c);
            Inheritance inheritance = c.getAnnotation(Inheritance.class);
            InheritanceType type = inheritance == null ? InheritanceType.NONE : inheritance.value();

            if (type == InheritanceType.NONE) {
                break;
            }
        }

        List<FieldSpec> fieldSpecs = new ArrayList<>();
        boolean mergeAllowed = true;
        for (Class<?> c : classList) {
            Field[] fields = c.getDeclaredFields();

            Inheritance inheritance = c.getAnnotation(Inheritance.class);
            InheritanceType type = inheritance == null ? InheritanceType.MERGE : inheritance.value();

            List<FieldSpec> fieldFieldSpecs = Arrays.stream(fields)
                    .map((field) -> toFieldSpec(serializerProvider, field))
                    .filter(Objects::nonNull)
                    .toList();

            switch (type) {
                case BEFORE -> {
                    fieldSpecs.addAll(0, fieldFieldSpecs);
                    mergeAllowed = false;
                }
                case AFTER -> {
                    fieldSpecs.addAll(fieldFieldSpecs);
                    mergeAllowed = false;
                }
                case MERGE -> {
                    if (!mergeAllowed) {
                        throw new SerializationException("Merge inheritance is not allowed in case if one of the parent classes has BEFORE or AFTER inheritance type");
                    }

                    fieldSpecs.addAll(fieldFieldSpecs);
                    fieldSpecs.sort(Comparator.comparing(FieldSpec::order));
                }
            }
        }

        return fieldSpecs;
    }

    private FieldSpec toFieldSpec(SerializerProvider serializerProvider, Field field) {
        FieldSpec result = null;

        if (!Modifier.isTransient(field.getModifiers())) {
            Order order = field.getAnnotation(Order.class);

            if (order != null) {
                result = new FieldSpec(order.value(), field, provideFieldSerializer(serializerProvider, field));
                field.setAccessible(true);
            }
        }

        return result;
    }

    private Serializer<?> provideFieldSerializer(SerializerProvider serializerProvider, Field field) {
        return serializerProvider.provide(buildAnnotatedClassFromAnnotatedType(field.getAnnotatedType()));
    }

    private AnnotatedClass<?> buildAnnotatedClassFromAnnotatedType(AnnotatedType annotatedType) {
        List<AnnotatedClass<?>> elementsClasses = new ArrayList<>();

        Class<?> clazz = null;

        if (annotatedType instanceof AnnotatedArrayType arrayType) {
            AnnotatedClass<?> componentAnnotatedClass = buildAnnotatedClassFromAnnotatedType(arrayType.getAnnotatedGenericComponentType());
            elementsClasses.add(componentAnnotatedClass);
            clazz = Array.newInstance(componentAnnotatedClass.getType(), 0).getClass();
        } else if (annotatedType instanceof AnnotatedParameterizedType annotatedParameterizedType) {
            AnnotatedType[] argAnnotatedTypes = annotatedParameterizedType.getAnnotatedActualTypeArguments();

            for (AnnotatedType argAnnotatedType : argAnnotatedTypes) {
                elementsClasses.add(buildAnnotatedClassFromAnnotatedType(argAnnotatedType));
            }

            if (annotatedType.getType() instanceof ParameterizedType parameterizedType && parameterizedType.getRawType() instanceof Class<?> typeClass) {
                clazz = typeClass;
            }
        } else if (annotatedType.getType() instanceof Class<?> typeClass) {
            clazz = typeClass;
        }

        if (clazz == null) {
            throw new SerializationException("Unable to build annotated class from annotated type: %s".formatted(annotatedType.getType()));
        }

        return new AnnotatedClass<>(clazz, Arrays.asList(annotatedType.getAnnotations()), elementsClasses);
    }

    @Override
    public T read(DeserializationContext context, BinaryInputStream is) throws IOException, SerializationException {
        try {
            T result = getObjectClass().getConstructor().newInstance();
            for (FieldSpec fieldSpec : fieldsSpecs) {
                Object value = fieldSpec.serializer().read(context, is);
                fieldSpec.field().set(result, value);
            }

            return result;
        } catch (IllegalArgumentException | IllegalAccessException | InstantiationException |
                 InvocationTargetException | NoSuchMethodException | SecurityException e) {
            throw new SerializationException(String.format("Error during data deserialization. Class: %s", getObjectClass()), e);
        }
    }

    @Override
    public void write(SerializationContext context, BinaryOutputStream os, T obj) throws IOException, SerializationException {
        try {
            for (FieldSpec fieldSpec : fieldsSpecs) {
                var value = fieldSpec.field().get(obj);
                ((Serializer<Object>) fieldSpec.serializer()).write(context, os, value);
            }
        } catch (IllegalArgumentException | IllegalAccessException e) {
            throw new SerializationException("Error during data deserialization", e);
        }
    }

    private record FieldSpec(int order, Field field, Serializer<?> serializer) {
    }
}
