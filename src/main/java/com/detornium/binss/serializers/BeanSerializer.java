package com.detornium.binss.serializers;

import com.detornium.binss.*;
import com.detornium.binss.annotations.Order;
import com.detornium.binss.io.BinaryInputStream;
import com.detornium.binss.io.BinaryOutputStream;
import com.detornium.binss.providers.SerializerProvider;

import java.io.IOException;
import java.lang.annotation.Annotation;
import java.lang.reflect.*;
import java.util.*;
import java.util.stream.Collectors;

public class BeanSerializer<T> extends Serializer<T> {
    private final List<FieldSpec> fieldsSpecs;

    public BeanSerializer(BinssContext context, AnnotatedClass<T> annotatedClass) {
        super(annotatedClass.getType());

        fieldsSpecs = getFieldsSpecs(context.getSerializerProvider(), annotatedClass.getType());
    }

    private List<FieldSpec> getFieldsSpecs(SerializerProvider serializerProvider, Class<?> clazz) {
        return Arrays.stream(clazz.getDeclaredFields())
                .map((field) -> toFieldSpec(serializerProvider, field))
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(FieldSpec::getOrder))
                .collect(Collectors.toList());
    }

    private FieldSpec toFieldSpec(SerializerProvider serializerProvider, Field field) {
        FieldSpec result = null;

        if (!Modifier.isTransient(field.getModifiers())) {
            Order order = field.getAnnotation(Order.class);

            if (order != null) {
                result = new FieldSpec();
                result.setOrder(order.value());
                result.setField(field);
                result.setSerializer(provideFieldSerializer(serializerProvider, field));
            }

            field.setAccessible(true);
        }

        return result;
    }

    private Serializer<Object> provideFieldSerializer(SerializerProvider serializerProvider, Field field) {
        List<Annotation> annotations = Arrays.asList(field.getDeclaredAnnotations());
        Class<Object> fieldType = (Class<Object>) field.getType();
        List<AnnotatedClass<?>> elementAnnotatedClasses = null;

        if (fieldType.isArray()) {
            if (field.getAnnotatedType() instanceof AnnotatedArrayType arrayType) {
                AnnotatedType annotatedComponentType = arrayType.getAnnotatedGenericComponentType();

                elementAnnotatedClasses = List.of(new AnnotatedClass<>((Class<?>) annotatedComponentType.getType(),
                        Arrays.asList(annotatedComponentType.getAnnotations())));
            } else {
                throw new SerializationException(String.format("Cannot infer component type for class: %s field: %s", getObjectClass(), field.getName()));
            }
        } else if (Collection.class.isAssignableFrom(fieldType) || Map.class.isAssignableFrom(fieldType)) {
            if (field.getAnnotatedType() instanceof AnnotatedParameterizedType parameterizedType) {
                AnnotatedType[] annotatedTypes = parameterizedType.getAnnotatedActualTypeArguments();

                elementAnnotatedClasses = Arrays.stream(annotatedTypes)
                        .map(at -> new AnnotatedClass<>((Class<Object>) at.getType(), Arrays.asList(at.getAnnotations())))
                        .collect(Collectors.toList());
            } else {
                throw new SerializationException(String.format("Cannot infer element type for class: %s field: %s", getObjectClass(), field.getName()));
            }
        }

        return serializerProvider.provide(new AnnotatedClass<>(fieldType, annotations, elementAnnotatedClasses));
    }

    @Override
    public T read(DeserializationContext context, BinaryInputStream is) throws IOException, SerializationException {
        try {
            T result = getObjectClass().getConstructor().newInstance();
            for (FieldSpec fieldSpec : fieldsSpecs) {
                Object value = fieldSpec.getSerializer().read(context, is);
                fieldSpec.getField().set(result, value);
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
                var value = fieldSpec.getField().get(obj);
                fieldSpec.getSerializer().write(context, os, value);
            }
        } catch (IllegalArgumentException | IllegalAccessException e) {
            throw new SerializationException("Error during data deserialization", e);
        }
    }

    private static class FieldSpec {
        private int order;
        private Field field;
        private Serializer<Object> serializer;

        public int getOrder() {
            return order;
        }

        public void setOrder(int order) {
            this.order = order;
        }

        public Field getField() {
            return field;
        }

        public void setField(Field field) {
            this.field = field;
        }

        public Serializer<Object> getSerializer() {
            return serializer;
        }

        public void setSerializer(Serializer<Object> serializer) {
            this.serializer = serializer;
        }
    }

}
