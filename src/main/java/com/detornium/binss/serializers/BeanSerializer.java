package com.detornium.binss.serializers;

import com.detornium.binss.*;
import com.detornium.binss.annotations.Condition;
import com.detornium.binss.annotations.Offset;
import com.detornium.binss.annotations.Order;
import com.detornium.binss.annotations.RefPlaceholder;
import com.detornium.binss.expressions.Expression;
import com.detornium.binss.expressions.ExpressionParser;
import com.detornium.binss.expressions.ParseException;
import com.detornium.binss.expressions.ResolverBasedExpressionEvaluationContext;
import com.detornium.binss.io.BinaryInputStream;
import com.detornium.binss.io.BinaryOutputStream;
import com.detornium.binss.providers.SerializerProvider;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.*;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class BeanSerializer<T> extends Serializer<T> {
    private Class<? extends T> clazz;
    private List<FieldSpec> fieldsSpecs;


    public BeanSerializer(SerializerProvider serializerProvider, Class<T> clazz) {
        super(clazz);
        this.clazz = clazz;

        fieldsSpecs = getFieldsSpecs(serializerProvider, clazz);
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
                result.setOffset(field.getAnnotation(Offset.class));
                result.setRefPlaceholder(field.getAnnotation(RefPlaceholder.class));
                result.setSerializer(provideFieldSerializer(serializerProvider, field));
                result.setConditionExpression(provideConditionExpression(field));
            }

            field.setAccessible(true);
        }

        return result;
    }

    private Serializer<Object> provideFieldSerializer(SerializerProvider serializerProvider, Field field) {
        Serializer result = null;

        Annotations annotations = new Annotations(field.getDeclaredAnnotations());
        Class<?> fieldType = field.getType();

        if (fieldType.isArray()) {
            result = serializerProvider.provide(fieldType, annotations);
        } else if (Collection.class.isAssignableFrom(fieldType)) {
            // Field is a collection
            Class<Collection<Object>> collectionClass = (Class<Collection<Object>>) fieldType;
            Class<Object> elementType = null;
            Type genericType = field.getGenericType();
            if (genericType instanceof ParameterizedType parameterizedType) {
                Type[] typeArguments = parameterizedType.getActualTypeArguments();
                if (typeArguments.length == 1 && typeArguments[0] instanceof Class clazz) {
                    elementType = clazz;
                }
            } else {
                throw new SerializationException(String.format("Cannot infer element type for field: %s", field.getName()));
            }
            result = serializerProvider.provide(collectionClass, elementType, annotations);
        } else if (Map.class.isAssignableFrom(fieldType)) {
            Class<Map<Object, Object>> mapClass = (Class<Map<Object, Object>>) fieldType;
            Annotations keyAnnotations;
            Annotations valueAnnotations;

            Class<Object> keyType = null;
            Class<Object> valueType = null;

            AnnotatedType annotatedType = field.getAnnotatedType();
            if (annotatedType instanceof AnnotatedParameterizedType parameterizedType && parameterizedType.getAnnotatedActualTypeArguments().length == 2) {
                AnnotatedType[] annotatedTypes = parameterizedType.getAnnotatedActualTypeArguments();

                keyType = (Class<Object>) annotatedTypes[0].getType();
                keyAnnotations = new Annotations(annotatedTypes[0].getAnnotations());

                valueType = (Class<Object>) annotatedTypes[1].getType();
                valueAnnotations = new Annotations(annotatedTypes[1].getAnnotations());
            } else {
                throw new SerializationException(String.format("Cannot infer key and value types for field: %s", field.getName()));
            }
            result = serializerProvider.provide(mapClass, annotations, keyType, keyAnnotations, valueType, valueAnnotations);
        } else {
            result = serializerProvider.provide(fieldType, annotations);
        }

        return (Serializer<Object>) result;
    }

    public Expression provideConditionExpression(Field field) {
        return Optional.ofNullable(field.getAnnotation(Condition.class)).map(
                condition -> {
                    try {
                        return ExpressionParser.parse(condition.value());
                    } catch (ParseException e) {
                        throw new SerializationException(e);
                    }
                }).orElse(null);
    }

    @Override
    public T read(DeserializationContext context, BinaryInputStream is) throws IOException, SerializationException {
        try {
            T result = clazz.getConstructor().newInstance();
            for (FieldSpec fieldSpec : fieldsSpecs) {
                if (!checkCondition(fieldSpec.getConditionExpression(), context::getReferenceValue)) {
                    continue;
                }

                Offset offset = fieldSpec.getOffset();

                if (offset != null) {
                    int offsetValue = context.getReferenceValue(offset.ref(), Integer.class) //
                            .or(() -> Optional.of(offset.value())) //
                            .orElseThrow(() -> new SerializationException("Offset value not found"));

                    long skipCount = offsetValue - is.getCurrentOffset();
                    if (skipCount < 0) {
                        throw new SerializationException("Negative offset value");
                    }

                    while (skipCount > 0) {
                        long skipped = is.skip(skipCount);
                        if (skipped == 0) {
                            throw new SerializationException("Skip operation has failed");
                        }
                        skipCount -= skipped;
                    }
                }

                Object value = fieldSpec.getSerializer().read(context, is);
                fieldSpec.getField().set(result, value);

                RefPlaceholder refPlaceholder = fieldSpec.getRefPlaceholder();
                if (refPlaceholder != null) {
                    context.provideReferenceValue(refPlaceholder.value(), value);
                }
            }

            return result;
        } catch (IllegalArgumentException | IllegalAccessException | InstantiationException |
                 InvocationTargetException | NoSuchMethodException | SecurityException e) {
            throw new SerializationException("Error during data deserialization", e);
        }
    }

    @Override
    public void write(SerializationContext context, BinaryOutputStream os, T obj) throws IOException, SerializationException {
        try {
            for (FieldSpec fieldSpec : fieldsSpecs) {
                if (!checkCondition(fieldSpec.getConditionExpression(), context::getReferenceValue)) {
                    continue;
                }

                Offset offset = fieldSpec.getOffset();
                RefPlaceholder refPlaceholder = fieldSpec.getRefPlaceholder();

                if (offset != null) {
                    context.provideReferenceValue(offset.ref(), os.getCurrentOffset());
                }

                if (refPlaceholder != null && refPlaceholder.type() == RefPlaceholder.Type.REFERENCE) {
                    // estimate value size
                    long size;
                    try (BinaryOutputStream estimationOs = new BinaryOutputStream(OutputStream.nullOutputStream())) {
                        fieldSpec.getSerializer().write(context, estimationOs, fieldSpec.getField().get(obj));
                        size = estimationOs.getCurrentOffset();
                    }

                    BinaryOutputStream deferredWriteOutputStream = os.writeDeferred(size);
                    context.addValueProvisionListener(refPlaceholder.value(), fieldSpec.getField().getType(), value -> {
                        try (deferredWriteOutputStream) {
                            fieldSpec.getSerializer().write(context, deferredWriteOutputStream, value);
                        } catch (IllegalArgumentException | IOException e) {
                            throw new SerializationException("Error during data deserialization", e);
                        }
                    });
                } else {
                    var value = fieldSpec.getField().get(obj);
                    if (refPlaceholder != null) {
                        context.provideReferenceValue(refPlaceholder.value(), value);
                    }
                    fieldSpec.getSerializer().write(context, os, value);
                }
            }
        } catch (IllegalArgumentException | IllegalAccessException e) {
            throw new SerializationException("Error during data deserialization", e);
        }
    }

    private boolean checkCondition(Expression conditionExpression, Function<String, Object> variableResolver) {
        if (conditionExpression != null) {
            var evaluationContext = new ResolverBasedExpressionEvaluationContext(variableResolver);
            var evaluationResult = conditionExpression.evaluate(evaluationContext);
            if (evaluationResult instanceof Boolean booleanEvaluationResult) {
                return booleanEvaluationResult;
            } else {
                throw new SerializationException("Condition expression must evaluate to boolean");
            }
        }
        return true;
    }

    private static class FieldSpec {
        private int order;
        private Field field;
        private Serializer<Object> serializer;
        private Offset offset;
        private RefPlaceholder refPlaceholder;
        private Expression conditionExpression;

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

        public Offset getOffset() {
            return offset;
        }

        public void setOffset(Offset offset) {
            this.offset = offset;
        }

        public RefPlaceholder getRefPlaceholder() {
            return refPlaceholder;
        }

        public void setRefPlaceholder(RefPlaceholder refPlaceholder) {
            this.refPlaceholder = refPlaceholder;
        }

        public Expression getConditionExpression() {
            return conditionExpression;
        }

        public void setConditionExpression(Expression conditionExpression) {
            this.conditionExpression = conditionExpression;
        }
    }

}
