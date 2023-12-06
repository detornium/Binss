package com.detornium.binss;

import com.detornium.binss.io.BinaryInputStream;
import com.detornium.binss.io.BinaryOutputStream;
import com.detornium.binss.providers.SerializerProvider;
import com.detornium.binss.providers.ValueConverter;
import com.detornium.binss.providers.ValueConverterProvider;
import com.detornium.binss.providers.ValuesProvider;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class Binss<T> {
    private final Serializer<T> rootSerializer;

    private final BinssContext context;
    private final SerializerProvider serializerProvider;
    private final ValueConverterProvider valueConverterProvider;

    public Binss(Class<T> clazz) {

        this.context = new BinssContext() {
            @Override
            public SerializerProvider getSerializerProvider() {
                return serializerProvider;
            }

            @Override
            public ValueConverterProvider getValueConverterProvider() {
                return valueConverterProvider;
            }
        };

        this.serializerProvider = new SerializerProvider(context);
        this.valueConverterProvider = new ValueConverterProvider();

        /* String */
        registerConverter(String.class, Long.class, Long::parseLong);
        registerConverter(String.class, long.class, Long::parseLong);
        registerConverter(String.class, Integer.class, Integer::parseInt);
        registerConverter(String.class, int.class, Integer::parseInt);
        registerConverter(String.class, Short.class, Short::parseShort);
        registerConverter(String.class, short.class, Short::parseShort);
        registerConverter(String.class, Byte.class, Byte::parseByte);
        registerConverter(String.class, byte.class, Byte::parseByte);
        registerConverter(String.class, Float.class, Float::parseFloat);
        registerConverter(String.class, float.class, Float::parseFloat);
        registerConverter(String.class, Double.class, Double::parseDouble);
        registerConverter(String.class, double.class, Double::parseDouble);
        registerConverter(String.class, Boolean.class, Boolean::parseBoolean);
        registerConverter(String.class, boolean.class, Boolean::parseBoolean);

        /* Long */
        registerConverter(Long.class, long.class, Long::longValue);
        registerConverter(Long.class, String.class, String::valueOf);
        registerConverter(Long.class, Integer.class, Long::intValue);
        registerConverter(Long.class, int.class, Long::intValue);
        registerConverter(Long.class, Short.class, Long::shortValue);
        registerConverter(Long.class, short.class, Long::shortValue);
        registerConverter(Long.class, Byte.class, Long::byteValue);
        registerConverter(Long.class, byte.class, Long::byteValue);
        registerConverter(Long.class, Float.class, Long::floatValue);
        registerConverter(Long.class, float.class, Long::floatValue);
        registerConverter(Long.class, Double.class, Long::doubleValue);
        registerConverter(Long.class, double.class, Long::doubleValue);

        /* Primitive long */
        registerConverter(long.class, Long.class, Long::valueOf);
        registerConverter(long.class, String.class, String::valueOf);
        registerConverter(long.class, Integer.class, Long::intValue);
        registerConverter(long.class, int.class, Long::intValue);
        registerConverter(long.class, Short.class, Long::shortValue);
        registerConverter(long.class, short.class, Long::shortValue);
        registerConverter(long.class, Byte.class, Long::byteValue);
        registerConverter(long.class, byte.class, Long::byteValue);
        registerConverter(long.class, Float.class, Long::floatValue);
        registerConverter(long.class, float.class, Long::floatValue);
        registerConverter(long.class, Double.class, Long::doubleValue);
        registerConverter(long.class, double.class, Long::doubleValue);

        /* Integer */
        registerConverter(Integer.class, int.class, Integer::intValue);
        registerConverter(Integer.class, String.class, String::valueOf);
        registerConverter(Integer.class, Long.class, Integer::longValue);
        registerConverter(Integer.class, long.class, Integer::longValue);
        registerConverter(Integer.class, Short.class, Integer::shortValue);
        registerConverter(Integer.class, short.class, Integer::shortValue);
        registerConverter(Integer.class, Byte.class, Integer::byteValue);
        registerConverter(Integer.class, byte.class, Integer::byteValue);
        registerConverter(Integer.class, Float.class, Integer::floatValue);
        registerConverter(Integer.class, float.class, Integer::floatValue);
        registerConverter(Integer.class, Double.class, Integer::doubleValue);
        registerConverter(Integer.class, double.class, Integer::doubleValue);

        /* Primitive int */
        registerConverter(int.class, Integer.class, Integer::valueOf);
        registerConverter(int.class, String.class, String::valueOf);
        registerConverter(int.class, Long.class, Integer::longValue);
        registerConverter(int.class, long.class, Integer::longValue);
        registerConverter(int.class, Short.class, Integer::shortValue);
        registerConverter(int.class, short.class, Integer::shortValue);
        registerConverter(int.class, Byte.class, Integer::byteValue);
        registerConverter(int.class, byte.class, Integer::byteValue);
        registerConverter(int.class, Float.class, Integer::floatValue);
        registerConverter(int.class, float.class, Integer::floatValue);
        registerConverter(int.class, Double.class, Integer::doubleValue);
        registerConverter(int.class, double.class, Integer::doubleValue);

        /* Short */
        registerConverter(Short.class, short.class, Short::shortValue);
        registerConverter(Short.class, String.class, String::valueOf);
        registerConverter(Short.class, Long.class, Short::longValue);
        registerConverter(Short.class, long.class, Short::longValue);
        registerConverter(Short.class, Integer.class, Short::intValue);
        registerConverter(Short.class, int.class, Short::intValue);
        registerConverter(Short.class, Byte.class, Short::byteValue);
        registerConverter(Short.class, byte.class, Short::byteValue);
        registerConverter(Short.class, Float.class, Short::floatValue);
        registerConverter(Short.class, float.class, Short::floatValue);
        registerConverter(Short.class, Double.class, Short::doubleValue);
        registerConverter(Short.class, double.class, Short::doubleValue);

        /* Primitive short */
        registerConverter(short.class, Short.class, Short::valueOf);
        registerConverter(short.class, String.class, String::valueOf);
        registerConverter(short.class, Long.class, Short::longValue);
        registerConverter(short.class, long.class, Short::longValue);
        registerConverter(short.class, Integer.class, Short::intValue);
        registerConverter(short.class, int.class, Short::intValue);
        registerConverter(short.class, Byte.class, Short::byteValue);
        registerConverter(short.class, byte.class, Short::byteValue);
        registerConverter(short.class, Float.class, Short::floatValue);
        registerConverter(short.class, float.class, Short::floatValue);
        registerConverter(short.class, Double.class, Short::doubleValue);
        registerConverter(short.class, double.class, Short::doubleValue);

        /* Byte */
        registerConverter(Byte.class, byte.class, Byte::byteValue);
        registerConverter(Byte.class, String.class, String::valueOf);
        registerConverter(Byte.class, Long.class, Byte::longValue);
        registerConverter(Byte.class, long.class, Byte::longValue);
        registerConverter(Byte.class, Integer.class, Byte::intValue);
        registerConverter(Byte.class, int.class, Byte::intValue);
        registerConverter(Byte.class, Short.class, Byte::shortValue);
        registerConverter(Byte.class, short.class, Byte::shortValue);
        registerConverter(Byte.class, Float.class, Byte::floatValue);
        registerConverter(Byte.class, float.class, Byte::floatValue);
        registerConverter(Byte.class, Double.class, Byte::doubleValue);
        registerConverter(Byte.class, double.class, Byte::doubleValue);

        /* Primitive byte */
        registerConverter(byte.class, Byte.class, Byte::valueOf);
        registerConverter(byte.class, String.class, String::valueOf);
        registerConverter(byte.class, Long.class, Byte::longValue);
        registerConverter(byte.class, long.class, Byte::longValue);
        registerConverter(byte.class, Integer.class, Byte::intValue);
        registerConverter(byte.class, int.class, Byte::intValue);
        registerConverter(byte.class, Short.class, Byte::shortValue);
        registerConverter(byte.class, short.class, Byte::shortValue);
        registerConverter(byte.class, Float.class, Byte::floatValue);
        registerConverter(byte.class, float.class, Byte::floatValue);
        registerConverter(byte.class, Double.class, Byte::doubleValue);
        registerConverter(byte.class, double.class, Byte::doubleValue);

        /* Float */
        registerConverter(Float.class, float.class, Float::floatValue);
        registerConverter(Float.class, String.class, String::valueOf);
        registerConverter(Float.class, Long.class, Float::longValue);
        registerConverter(Float.class, long.class, Float::longValue);
        registerConverter(Float.class, Integer.class, Float::intValue);
        registerConverter(Float.class, int.class, Float::intValue);
        registerConverter(Float.class, Short.class, Float::shortValue);
        registerConverter(Float.class, short.class, Float::shortValue);
        registerConverter(Float.class, Byte.class, Float::byteValue);
        registerConverter(Float.class, byte.class, Float::byteValue);
        registerConverter(Float.class, Double.class, Float::doubleValue);
        registerConverter(Float.class, double.class, Float::doubleValue);

        /* Primitive float */
        registerConverter(float.class, Float.class, Float::valueOf);
        registerConverter(float.class, String.class, String::valueOf);
        registerConverter(float.class, Long.class, Float::longValue);
        registerConverter(float.class, long.class, Float::longValue);
        registerConverter(float.class, Integer.class, Float::intValue);
        registerConverter(float.class, int.class, Float::intValue);
        registerConverter(float.class, Short.class, Float::shortValue);
        registerConverter(float.class, short.class, Float::shortValue);
        registerConverter(float.class, Byte.class, Float::byteValue);
        registerConverter(float.class, byte.class, Float::byteValue);
        registerConverter(float.class, Double.class, Float::doubleValue);
        registerConverter(float.class, double.class, Float::doubleValue);

        /* Double */
        registerConverter(Double.class, double.class, Double::doubleValue);
        registerConverter(Double.class, String.class, String::valueOf);
        registerConverter(Double.class, Long.class, Double::longValue);
        registerConverter(Double.class, long.class, Double::longValue);
        registerConverter(Double.class, Integer.class, Double::intValue);
        registerConverter(Double.class, int.class, Double::intValue);
        registerConverter(Double.class, Short.class, Double::shortValue);
        registerConverter(Double.class, short.class, Double::shortValue);
        registerConverter(Double.class, Byte.class, Double::byteValue);
        registerConverter(Double.class, byte.class, Double::byteValue);
        registerConverter(Double.class, Float.class, Double::floatValue);
        registerConverter(Double.class, float.class, Double::floatValue);

        /* Primitive double */
        registerConverter(double.class, Double.class, Double::valueOf);
        registerConverter(double.class, String.class, String::valueOf);
        registerConverter(double.class, Long.class, Double::longValue);
        registerConverter(double.class, long.class, Double::longValue);
        registerConverter(double.class, Integer.class, Double::intValue);
        registerConverter(double.class, int.class, Double::intValue);
        registerConverter(double.class, Short.class, Double::shortValue);
        registerConverter(double.class, short.class, Double::shortValue);
        registerConverter(double.class, Byte.class, Double::byteValue);
        registerConverter(double.class, byte.class, Double::byteValue);
        registerConverter(double.class, Float.class, Double::floatValue);
        registerConverter(double.class, float.class, Double::floatValue);

        /* Boolean */
        registerConverter(Boolean.class, boolean.class, Boolean::booleanValue);
        registerConverter(Boolean.class, String.class, String::valueOf);

        /* Primitive boolean */
        registerConverter(boolean.class, Boolean.class, Boolean::valueOf);
        registerConverter(boolean.class, String.class, String::valueOf);

        this.rootSerializer = serializerProvider.provide(new AnnotatedClass<>(clazz));
    }

    public <CT, CR> void registerConverter(Class<CT> from, Class<CR> to, ValueConverter<CT, CR> converter) {
        valueConverterProvider.registerConverter(from, to, converter);
    }

    public void serialize(OutputStream os, T obj) throws IOException {
        SerializationContext context = new SerializationContext(new ValuesProvider(valueConverterProvider));
        rootSerializer.write(context, new BinaryOutputStream(os), obj);
    }

    public T deserialize(InputStream is) throws IOException {
        DeserializationContext context = new DeserializationContext(new ValuesProvider(valueConverterProvider));
        return rootSerializer.read(context, new BinaryInputStream(is));
    }
}
