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

    private Class<T> clazz;
    private Serializer<T> rootSerializer;

    private BinssContext context;
    private SerializerProvider serializerProvider;
    private ValueConverterProvider valueConverterProvider;

    public Binss(Class<T> clazz) {
        this.clazz = clazz;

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
        registerConverter(String.class, Integer.class, Integer::parseInt);
        registerConverter(String.class, Short.class, Short::parseShort);
        registerConverter(String.class, Byte.class, Byte::parseByte);

        /* Long */
        registerConverter(Long.class, long.class, Long::longValue);
        registerConverter(long.class, Long.class, Long::valueOf);
        registerConverter(Long.class, String.class, String::valueOf);
        registerConverter(Long.class, Integer.class, Long::intValue);
        registerConverter(Long.class, Short.class, Long::shortValue);
        registerConverter(Long.class, Byte.class, Long::byteValue);

        /* Integer */
        registerConverter(Integer.class, int.class, Integer::intValue);
        registerConverter(int.class, Integer.class, Integer::valueOf);
        registerConverter(Integer.class, String.class, String::valueOf);
        registerConverter(Integer.class, Long.class, Integer::longValue);
        registerConverter(Integer.class, Short.class, Integer::shortValue);
        registerConverter(Integer.class, Byte.class, Integer::byteValue);

        /* Short */
        registerConverter(Short.class, short.class, Short::shortValue);
        registerConverter(short.class, Short.class, Short::valueOf);
        registerConverter(Short.class, String.class, String::valueOf);
        registerConverter(Short.class, Long.class, Short::longValue);
        registerConverter(Short.class, Integer.class, Short::intValue);
        registerConverter(Short.class, Byte.class, Short::byteValue);

        /* Byte */
        registerConverter(Byte.class, byte.class, Byte::byteValue);
        registerConverter(byte.class, Byte.class, Byte::valueOf);
        registerConverter(Byte.class, String.class, String::valueOf);
        registerConverter(Byte.class, Long.class, Byte::longValue);
        registerConverter(Byte.class, Integer.class, Byte::intValue);
        registerConverter(Byte.class, Short.class, Byte::shortValue);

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
