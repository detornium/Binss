package com.detornium.binss;

import com.detornium.binss.io.BinaryInputStream;
import com.detornium.binss.io.BinaryOutputStream;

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
        registerConterter(String.class, Long.class, Long::parseLong);
        registerConterter(String.class, Integer.class, Integer::parseInt);
        registerConterter(String.class, Short.class, Short::parseShort);
        registerConterter(String.class, Byte.class, Byte::parseByte);

        /* Long */
        registerConterter(Long.class, String.class, String::valueOf);
        registerConterter(Long.class, Integer.class, Long::intValue);
        registerConterter(Long.class, Short.class, Long::shortValue);
        registerConterter(Long.class, Byte.class, Long::byteValue);

        /* Integer */
        registerConterter(Integer.class, String.class, String::valueOf);
        registerConterter(Integer.class, Long.class, Integer::longValue);
        registerConterter(Integer.class, Short.class, Integer::shortValue);
        registerConterter(Integer.class, Byte.class, Integer::byteValue);

        /* Short */
        registerConterter(Short.class, String.class, String::valueOf);
        registerConterter(Short.class, Long.class, Short::longValue);
        registerConterter(Short.class, Integer.class, Short::intValue);
        registerConterter(Short.class, Byte.class, Short::byteValue);

        /* Byte */
        registerConterter(Byte.class, String.class, String::valueOf);
        registerConterter(Byte.class, Long.class, Byte::longValue);
        registerConterter(Byte.class, Integer.class, Byte::intValue);
        registerConterter(Byte.class, Short.class, Byte::shortValue);

        this.rootSerializer = serializerProvider.provide(clazz);
    }

    public <CT, CR> void registerConterter(Class<CT> from, Class<CR> to, ValueConverter<CT, CR> converter) {
        valueConverterProvider.registerConterter(from, to, converter);
    }

    public void serialize(OutputStream os, T obj) throws IOException {
        SerializationContext context = new SerializationContext(this.context);
        rootSerializer.write(context, new BinaryOutputStream(os), obj);
    }

    public T deserialize(InputStream is) throws IOException {
        DeserializationContext context = new DeserializationContext(this.context);
        return rootSerializer.read(context, new BinaryInputStream(is));
    }
}
