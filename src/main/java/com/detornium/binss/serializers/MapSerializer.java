package com.detornium.binss.serializers;

import com.detornium.binss.*;
import com.detornium.binss.io.BinaryInputStream;
import com.detornium.binss.io.BinaryOutputStream;

import java.io.EOFException;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.*;
import java.util.function.Supplier;

public class MapSerializer<K, V, T extends Map<K, V>> extends AbstractSequenceSerializer<T> {
    private final Supplier<T> mapSupplier;

    private final Serializer<K> keySerializer;
    private final Serializer<V> valueSerializer;

    public MapSerializer(BinssContext context, AnnotatedClass<T> annotatedClass) {
        super(annotatedClass);

        var mapClass = annotatedClass.getType();

        var serializerProvider = context.getSerializerProvider();
        keySerializer = serializerProvider.provide(annotatedClass.getElementsClass(0));
        valueSerializer = serializerProvider.provide(annotatedClass.getElementsClass(1));

        if (mapClass.isInterface()) {
            if (Map.class.equals(mapClass)) {
                this.mapSupplier = () -> (T) new LinkedHashMap<K, V>();
            } else if (NavigableMap.class.equals(mapClass) || SortedMap.class.equals(mapClass)) {
                this.mapSupplier = () -> (T) new TreeMap<K, V>();
            } else {
                throw new SerializationException(String.format("Unsupported map interface: %s", mapClass));
            }
        } else if (EnumMap.class.equals(mapClass)) {
            this.mapSupplier = () -> (T) (Map<?, ?>) new EnumMap(annotatedClass.getElementsClass(0).getType());
        } else {
            this.mapSupplier = () -> {
                try {
                    return mapClass.getConstructor().newInstance();
                } catch (InstantiationException | IllegalAccessException | InvocationTargetException |
                         NoSuchMethodException e) {
                    throw new SerializationException(e);
                }
            };
        }
    }

    @Override
    protected T readSequence(DeserializationContext context, BinaryInputStream is, Integer length) throws IOException {
        int readLength = length == null ? Integer.MAX_VALUE : length;

        T result = null;
        long offset = 0;
        try {
            result = mapSupplier.get();
            for (int idx = 0; idx < readLength; idx++) {
                offset = is.getCurrentOffset();
                Object key = keySerializer.read(context, is);
                Object value = valueSerializer.read(context, is);
                result.put((K) key, (V) value);
            }
        } catch (EOFException eofException) {
            if (length != null || offset != is.getCurrentOffset()) {
                throw new SerializationException("Unexpected end of stream", eofException);
            }
        }

        return result;
    }

    @Override
    protected int writeSequence(SerializationContext context, BinaryOutputStream os, T obj) throws IOException {
        for (Map.Entry<K, V> entry : obj.entrySet()) {
            keySerializer.write(context, os, entry.getKey());
            valueSerializer.write(context, os, entry.getValue());
        }

        return obj.size();
    }
}
