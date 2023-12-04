package com.detornium.binss.serializers;

import com.detornium.binss.*;
import com.detornium.binss.annotations.EnumType;
import com.detornium.binss.io.BinaryInputStream;
import com.detornium.binss.io.BinaryOutputStream;
import com.detornium.binss.providers.ValueConverter;
import com.detornium.binss.providers.ValueConverterProvider;
import com.detornium.binss.util.Ref;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class EnumSerializer<T extends Enum<T>> extends Serializer<T> {
    private ReadFunction<T> readFunction;
    private WriteFunction<T> writeFunction;

    public EnumSerializer(BinssContext context, AnnotatedClass<T> annotatedClass) {
        super(annotatedClass.getType());

        var enumType = annotatedClass.getAnnotationByClass(EnumType.class)
                .orElseThrow(() -> new SerializationException("No EnumType annotation found"));

        switch (enumType.value()) {
            case UNSIGNED_BYTE ->
                    initReadWriteFunctions(BinaryInputStream::readUnsignedByte, BinaryOutputStream::writeUnsignedByte, Integer.class, enumType, context);
            case SIGNED_BYTE ->
                    initReadWriteFunctions(BinaryInputStream::readByte, BinaryOutputStream::writeByte, Byte.class, enumType, context);
            case UNSIGNED_SHORT ->
                    initReadWriteFunctions(BinaryInputStream::readUnsignedShort, BinaryOutputStream::writeUnsignedShort, Integer.class, enumType, context);
            case SIGNED_SHORT ->
                    initReadWriteFunctions(BinaryInputStream::readShort, BinaryOutputStream::writeShort, Short.class, enumType, context);
            case UNSIGNED_INT ->
                    initReadWriteFunctions(BinaryInputStream::readUnsignedInt, BinaryOutputStream::writeUnsignedInt, Long.class, enumType, context);
            case SIGNED_INT ->
                    initReadWriteFunctions(BinaryInputStream::readInt, BinaryOutputStream::writeInt, Integer.class, enumType, context);
            case SIGNED_LONG ->
                    initReadWriteFunctions(BinaryInputStream::readLong, BinaryOutputStream::writeLong, Long.class, enumType, context);
            case FLOAT ->
                    initReadWriteFunctions(BinaryInputStream::readFloat, BinaryOutputStream::writeFloat, Float.class, enumType, context);
            case DOUBLE ->
                    initReadWriteFunctions(BinaryInputStream::readDouble, BinaryOutputStream::writeDouble, Double.class, enumType, context);
            case STRING -> {
                int length = enumType.length();
                initReadWriteFunctions(is -> is.readNullTerminatedString(length), (os, str) -> os.writeNullTerminatedString(str, length), String.class, enumType, context);
            }
        }
    }


    private <I, S> void initReadWriteFunctions(ReadFunction<S> readFunction, WriteFunction<S> writeFunction, Class<S> storageClass,
                                               EnumType enumType, BinssContext context) {

        var valueConverterProvider = context.getValueConverterProvider();

        EnumTransformer<I, T> transformer = createEnumTransformer(getObjectClass(), enumType);
        Class<I> internalRepresentationClass = transformer.getValueType();

        ValueConverter<S, I> readConverter = storageClass != internalRepresentationClass ? provideValueConverter(storageClass, internalRepresentationClass, valueConverterProvider) : null;
        ReadFunction<I> internalReadFunction = readConverter == null ? (is) -> (I) readFunction.read(is) : (is) -> readConverter.convert(readFunction.read(is));
        this.readFunction = (is) -> transformer.valueToEnum(internalReadFunction.read(is));

        ValueConverter<I, S> writeConverter = storageClass != internalRepresentationClass ? provideValueConverter(internalRepresentationClass, storageClass, valueConverterProvider) : null;
        WriteFunction<I> internalWriteFunction = writeConverter == null ? (os, obj) -> writeFunction.write(os, (S) obj) : (os, obj) -> writeFunction.write(os, writeConverter.convert(obj));
        this.writeFunction = (os, obj) -> internalWriteFunction.write(os, transformer.enumToValue(obj));
    }

    @SuppressWarnings("unchecked")
    private static <I, T extends Enum<T>> EnumTransformer<I, T> createEnumTransformer(Class<T> clazz, EnumType enumType) {
        return (EnumTransformer<I, T>) switch (enumType.valueRetrieval()) {
            case ORDINAL -> new OrdinalValueTransformer<>(clazz);
            case NAME -> new EnumLiteralValueTransformer<>(clazz);
            case LOOKUP ->
                    new EnumAccessorLookupValueTransformer<>(clazz, enumType.valueRetrievalMethod(), enumType.lookupMethod());
        };
    }

    private <S, R> ValueConverter<S, R> provideValueConverter(Class<S> srcClass, Class<R> resClass, ValueConverterProvider valueConverterProvider) {
        return valueConverterProvider.provideValueConverter(srcClass, resClass).orElseThrow(() -> new SerializationException("No converter found for " + srcClass + " -> " + resClass));
    }

    @Override
    public T read(DeserializationContext context, BinaryInputStream is) throws IOException {
        return readFunction.read(is);
    }

    @Override
    public void write(SerializationContext context, BinaryOutputStream os, T obj) throws IOException {
        if (obj == null) {
            throw new SerializationException("Null cannot be serialized");
        }

        writeFunction.write(os, obj);
    }

    private interface EnumTransformer<T, E extends Enum<E>> {
        Class<T> getValueType();

        T enumToValue(E obj);

        E valueToEnum(T value);
    }

    private static class OrdinalValueTransformer<E extends Enum<E>> implements EnumTransformer<Integer, E> {
        private final Class<E> enumClass;

        public OrdinalValueTransformer(Class<E> enumClass) {
            this.enumClass = enumClass;
        }

        @Override
        public Class<Integer> getValueType() {
            return Integer.class;
        }

        @Override
        public Integer enumToValue(E obj) {
            return obj.ordinal();
        }

        @Override
        public E valueToEnum(Integer value) {
            return enumClass.getEnumConstants()[value];
        }
    }

    private static class EnumLiteralValueTransformer<E extends Enum<E>> implements EnumTransformer<String, E> {
        private final Class<E> enumClass;

        public EnumLiteralValueTransformer(Class<E> enumClass) {
            this.enumClass = enumClass;
        }

        @Override
        public Class<String> getValueType() {
            return String.class;
        }

        @Override
        public String enumToValue(E obj) {
            return obj.name();
        }

        @Override
        public E valueToEnum(String value) {
            return Enum.valueOf(enumClass, value);
        }
    }

    private static class EnumAccessorLookupValueTransformer<T, E extends Enum<E>> implements EnumTransformer<T, E> {
        private final Class<T> valueClass;

        private Method valueRetrievalMethod;

        private Method lookupMethod;
        private Map<T, E> lookupMap;

        public EnumAccessorLookupValueTransformer(Class<E> enumClass, String valueRetrievalMethodName, String valueLookupMethodName) {
            Ref<Method[]> methodsRef = new Ref<>();
            try {
                if (!valueRetrievalMethodName.isBlank()) {
                    valueRetrievalMethod = enumClass.getMethod(valueRetrievalMethodName);
                }

                if (valueRetrievalMethod == null) {
                    Method[] methods = methodsRef.get(enumClass::getDeclaredMethods);
                    valueRetrievalMethod = Stream.of(methods)
                            .filter(method -> method.getAnnotation(EnumType.Value.class) != null)
                            .findFirst()
                            .orElseThrow(() -> new SerializationException("No value retrieval method found"));
                }

                valueClass = (Class<T>) valueRetrievalMethod.getReturnType();

                if (!valueLookupMethodName.isBlank()) {
                    lookupMethod = enumClass.getMethod(valueLookupMethodName, valueClass);
                }

                if (lookupMethod == null) {
                    Method[] methods = methodsRef.get(enumClass::getDeclaredMethods);
                    lookupMethod = Stream.of(methods)
                            .filter(method -> method.getAnnotation(EnumType.Lookup.class) != null)
                            .findFirst()
                            .orElse(null);

                    if (lookupMethod != null) {
                        if (!lookupMethod.getReturnType().equals(enumClass)) {
                            throw new SerializationException("Lookup method return type must be " + enumClass);
                        }

                        if (lookupMethod.getParameterCount() != 1 || !lookupMethod.getParameterTypes()[0].equals(valueClass)) {
                            throw new SerializationException("Lookup method must have one parameter of type " + valueClass);
                        }
                    }


                }

                if (lookupMethod == null) {
                    lookupMap = Stream.of(enumClass.getEnumConstants())
                            .collect(Collectors.toMap(this::enumToValue, e -> e));
                }


            } catch (NoSuchMethodException e) {
                throw new SerializationException(e);
            }
        }

        @Override
        public Class<T> getValueType() {
            return valueClass;
        }

        @Override
        @SuppressWarnings("unchecked")
        public T enumToValue(E obj) {
            try {
                return (T) valueRetrievalMethod.invoke(obj);
            } catch (InvocationTargetException | IllegalAccessException e) {
                throw new SerializationException(e);
            }
        }

        @Override
        @SuppressWarnings("unchecked")
        public E valueToEnum(T value) {
            try {
                return lookupMethod != null ? (E) lookupMethod.invoke(null, value) : lookupMap.get(value);
            } catch (InvocationTargetException | IllegalAccessException e) {
                throw new SerializationException(e);
            }
        }
    }
}
