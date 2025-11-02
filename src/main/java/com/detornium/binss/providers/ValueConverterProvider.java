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

import com.detornium.binss.SerializationException;
import com.detornium.binss.util.ArrayUtils;

import java.lang.invoke.*;
import java.util.*;

public class ValueConverterProvider {
    private static final ValueConverter<Object, Object> IDENTITY_CONVERTER = v -> v;

    private static final Map<Class<?>, Class<?>> PRIMITIVE_TO_OBJ_MAP = Collections.unmodifiableMap(new HashMap<>(Map.of(
            byte.class, Byte.class,
            short.class, Short.class,
            int.class, Integer.class,
            long.class, Long.class,
            float.class, Float.class,
            double.class, Double.class,
            boolean.class, Boolean.class)));

    private static final Map<Class<?>, Map<Class<?>, ValueConverter<Object, Object>>> DEFAULT_CONVERTERS = new HashMap<>();

    private final Map<Class<?>, Map<Class<?>, ValueConverter<Object, Object>>> converters = new HashMap<>();

    static {
        initDefaultConverters();
    }

    @SuppressWarnings("unchecked")
    public <T, R> void registerConverter(Class<T> from, Class<R> to, ValueConverter<T, R> converter) {
        converters.computeIfAbsent(from, k -> new HashMap<>()).put(to, (ValueConverter<Object, Object>) converter);
    }

    @SuppressWarnings("unchecked")
    public <T, R> Optional<ValueConverter<T, R>> provideValueConverter(Class<T> from, Class<R> to) {
        var defaultConverter = to.isAssignableFrom(from)
                ? Optional.of((ValueConverter<T, R>) IDENTITY_CONVERTER)
                : Optional.ofNullable(DEFAULT_CONVERTERS.get(from)).map(toConverters -> (ValueConverter<T, R>) toConverters.get(to));

        return defaultConverter.or(() ->
                Optional.ofNullable(converters.get(from)).map(toConverters -> (ValueConverter<T, R>) toConverters.get(to)));
    }

    @SuppressWarnings("unchecked")
    public <T> T convertValue(Object value, Class<T> valueClass) {
        if (value != null) {
            Optional<ValueConverter<Object, T>> optionalConverter = provideValueConverter((Class<Object>) value.getClass(), valueClass);
            return optionalConverter.orElseThrow(() -> new SerializationException(String.format("Value from class %s to class %s not found", value.getClass().getName(), valueClass.getName()))).convert(value);
        }

        return null;
    }

    private static void initDefaultConverters() {
        registerDefaultNumberConverters();
        registerDefaultStringConverters();
        registerDefaultNumberArrayConverters();
        registerDefaultStringArrayConverters();
    }

    @SuppressWarnings("unchecked")
    private static void registerDefaultNumberConverters() {
        List<Class<? extends Number>> classes = List.of(
                byte.class, short.class, int.class, long.class, float.class, double.class,
                Byte.class, Short.class, Integer.class, Long.class, Float.class, Double.class);

        for (Class<? extends Number> from : classes) {
            for (Class<? extends Number> to : classes) {
                if (from != to) {
                    ValueConverter<Number, Number> converter = numberToNumberConverter(to);
                    registerDefaultConverter((Class<Number>) from, (Class<Number>) to, converter);
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static void registerDefaultStringConverters() {
        List<Class<?>> classes = List.of(
                byte.class, short.class, int.class, long.class, float.class, double.class,
                Byte.class, Short.class, Integer.class, Long.class, Float.class, Double.class,
                boolean.class, Boolean.class);

        for (Class<?> clazz : classes) {
            // to String
            registerDefaultConverter(clazz, String.class, String::valueOf);

            // from String
            registerDefaultConverter(String.class, clazz, (ValueConverter) stringToObjectConverter(clazz));
        }
    }

    @SuppressWarnings("unchecked")
    private static void registerDefaultNumberArrayConverters() {
        List<Class<?>> classes = List.of(
                byte[].class, short[].class, int[].class, long[].class, float[].class, double[].class,
                Byte[].class, Short[].class, Integer[].class, Long[].class, Float[].class, Double[].class);

        for (Class<?> from : classes) {
            for (Class<?> to : classes) {
                if (from != to) {
                    ValueConverter<Object, Object> converter = null;
                    if (from.getComponentType().isPrimitive() && to.getComponentType().isPrimitive()) {
                        // conversion from primitive array to primitive array
                        String methodName = "convert%sTo%sArray".formatted(capitalize(from.getComponentType().getSimpleName()), capitalize(to.getComponentType().getSimpleName()));
                        converter = staticMethodToLambda(ValueConverter.class, ArrayUtils.class, methodName, to, from);
                    } else if (from.getComponentType().isPrimitive()) {
                        if (to.getComponentType() == PRIMITIVE_TO_OBJ_MAP.get(from.getComponentType())) {
                            // conversion from primitive array to corresponding object array
                            converter = staticMethodToLambda(ValueConverter.class, ArrayUtils.class, "convertToObjectsArray", to, from);
                        } else {
                            // conversion from primitive array to different object array using ValueConverter
                            var numberConverter = numberToNumberConverter((Class<? extends Number>) to.getComponentType());
                            var toObjectsArrayFunction = staticMethodToLambda(ToObjectsArrayFunction.class, ArrayUtils.class, "convertToObjectsArray", Object[].class, from, Class.class, ValueConverter.class);
                            converter = (i) -> toObjectsArrayFunction.convert(i, to.getComponentType(), numberConverter);
                        }
                    } else if (to.getComponentType().isPrimitive()) {
                        if (from.getComponentType() == PRIMITIVE_TO_OBJ_MAP.get(to.getComponentType())) {
                            // conversion from object array to corresponding primitive array
                            String methodName = "convertTo%sArray".formatted(capitalize(to.getComponentType().getSimpleName()));
                            converter = staticMethodToLambda(ValueConverter.class, ArrayUtils.class, methodName, to, from);
                        } else {
                            // conversion from object array to primitive array of different type using ValueConverter
                            String methodName = "convertTo%sArray".formatted(capitalize(to.getComponentType().getSimpleName()));
                            var numberConverter = numberToNumberConverter((Class<? extends Number>) to.getComponentType());
                            var toArrayFunction = staticMethodToLambda(ToArrayFunction.class, ArrayUtils.class, methodName, to, Object[].class, ValueConverter.class);
                            converter = (i) -> toArrayFunction.convert((Object[]) i, (ValueConverter) numberConverter);
                        }
                    } else {
                        // conversion from object array to object array of different type using ValueConverter
                        var numberConverter = numberToNumberConverter((Class<? extends Number>) to.getComponentType());
                        var toArrayFunction = staticMethodToLambda(ToObjectsArrayFunction.class, ArrayUtils.class, "convertArray", Object[].class, Object[].class, Class.class, ValueConverter.class);
                        converter = (i) -> toArrayFunction.convert(i, to.getComponentType(), numberConverter);
                    }

                    registerDefaultConverter((Class<Object>) from, (Class<Object>) to, converter);
                }
            }
        }
    }

    private static void registerDefaultStringArrayConverters() {
        List<Class<?>> classes = List.of(
                byte[].class, short[].class, int[].class, long[].class, float[].class, double[].class,
                Byte[].class, Short[].class, Integer[].class, Long[].class, Float[].class, Double[].class);

        for (Class<?> to : classes) {
            ValueConverter objectToStringConverter = String::valueOf;
            ValueConverter stringToObjectConverter = stringToObjectConverter(to.getComponentType());
            if (to.getComponentType().isPrimitive()) {
                // primitive array to string array
                var toObjectsArrayFunction = staticMethodToLambda(ToObjectsArrayFunction.class, ArrayUtils.class, "convertToObjectsArray", Object[].class, to, Class.class, ValueConverter.class);
                registerDefaultConverter(to, String[].class, (ValueConverter) ((i) -> toObjectsArrayFunction.convert(i, String.class, objectToStringConverter)));

                // string array to primitive array
                String methodName = "convertTo%sArray".formatted(capitalize(capitalize(to.getComponentType().getSimpleName())));
                var toArrayFunction = staticMethodToLambda(ToArrayFunction.class, ArrayUtils.class, methodName, to, Object[].class, ValueConverter.class);
                registerDefaultConverter(String[].class, to, (ValueConverter) ((i) -> toArrayFunction.convert((Object[]) i, (ValueConverter) stringToObjectConverter)));
            } else {
                // object array to string array
                registerDefaultConverter(to, String[].class, (i) -> ArrayUtils.convertArray((Object[]) i, String.class, objectToStringConverter));

                // string array to object array
                registerDefaultConverter(String[].class, (Class<Object[]>) to, (i) -> ArrayUtils.convertArray(i, (Class<Object>) to.getComponentType(), stringToObjectConverter));
            }
        }
    }

    private static ValueConverter<String, Object> stringToObjectConverter(Class<?> clazz) {
        if (clazz == byte.class || clazz == Byte.class) {
            return Byte::parseByte;
        } else if (clazz == short.class || clazz == Short.class) {
            return Short::parseShort;
        } else if (clazz == int.class || clazz == Integer.class) {
            return Integer::parseInt;
        } else if (clazz == long.class || clazz == Long.class) {
            return Long::parseLong;
        } else if (clazz == float.class || clazz == Float.class) {
            return Float::parseFloat;
        } else if (clazz == double.class || clazz == Double.class) {
            return Double::parseDouble;
        } else if (clazz == boolean.class || clazz == Boolean.class) {
            return Boolean::parseBoolean;
        }

        return null;
    }

    private static ValueConverter<Number, Number> numberToNumberConverter(Class<? extends Number> to) {
        if (to == byte.class || to == Byte.class) {
            return Number::byteValue;
        } else if (to == short.class || to == Short.class) {
            return Number::shortValue;
        } else if (to == int.class || to == Integer.class) {
            return Number::intValue;
        } else if (to == long.class || to == Long.class) {
            return Number::longValue;
        } else if (to == float.class || to == Float.class) {
            return Number::floatValue;
        } else if (to == double.class || to == Double.class) {
            return Number::doubleValue;
        }

        throw new SerializationException("Cannot find converter for " + to.getTypeName());
    }

    @FunctionalInterface
    private interface ToObjectsArrayFunction<T> {
        Object convert(Object array, Class<T> toClass, ValueConverter<Object, Object> converter);
    }

    @FunctionalInterface
    private interface ToArrayFunction<R, T> {
        R convert(T[] array, ValueConverter<Object, Object> converter);
    }

    private static String capitalize(String str) {
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

    @SuppressWarnings("unchecked")
    private static <L> L staticMethodToLambda(Class<L> functionalInterfaceClass, Class<?> methodClass, String methodName, Class<?> returnType, Class<?>... argTypes) {
        MethodType methodType = MethodType.methodType(returnType, argTypes);
        MethodHandles.Lookup lookup = MethodHandles.lookup();
        MethodHandle methodHandle = null;
        try {
            methodHandle = lookup.findStatic(methodClass, methodName, methodType);

            CallSite site = LambdaMetafactory.metafactory(
                    lookup,
                    functionalInterfaceClass.getDeclaredMethods()[0].getName(),
                    MethodType.methodType(functionalInterfaceClass),
                    MethodType.methodType(functionalInterfaceClass.getDeclaredMethods()[0].getReturnType(), functionalInterfaceClass.getDeclaredMethods()[0].getParameterTypes()),
                    methodHandle,
                    methodType);

            return (L) site.getTarget().invoke();
        } catch (Throwable e) {
            throw new SerializationException(e);
        }
    }

    @SuppressWarnings("unchecked")
    private static <T, R> void registerDefaultConverter(Class<T> from, Class<R> to, ValueConverter<T, R> converter) {
        DEFAULT_CONVERTERS.computeIfAbsent(from, k -> new HashMap<>()).put(to, (ValueConverter<Object, Object>) converter);
    }
}
