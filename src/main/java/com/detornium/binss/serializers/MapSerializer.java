package com.detornium.binss.serializers;

import com.detornium.binss.*;
import com.detornium.binss.annotations.SequenceLength;
import com.detornium.binss.io.BinaryInputStream;
import com.detornium.binss.io.BinaryOutputStream;

import java.io.EOFException;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.*;
import java.util.function.Supplier;

import static com.detornium.binss.annotations.SequenceLength.NO_REFERENCE;
import static com.detornium.binss.annotations.SequenceLength.VALUE_NOT_SET;

public class MapSerializer<K, V, T extends Map<K, V>> extends AbstractSerializer<T> {
    private final Supplier<T> mapSupplier;

    private final Serializer<K> keySerializer;
    private final Serializer<V> valueSerializer;

    private final SequenceLength sequenceLength;

    public MapSerializer(BinssContext context, AnnotatedClass<T> annotatedClass) {
        super(annotatedClass.getType());

        var mapClass = annotatedClass.getType();

        sequenceLength = annotatedClass.getAnnotationByClass(SequenceLength.class).orElse(null);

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
    public T read(DeserializationContext context, BinaryInputStream is) throws IOException, SerializationException {
        Optional<Integer> optionalLength = Optional.ofNullable(sequenceLength).flatMap(sl -> sl.value() != VALUE_NOT_SET ? Optional.of(sl.value()) : NO_REFERENCE.equals(sl.ref()) ? Optional.empty() : context.getReferenceValue(sl.ref(), Integer.class));
        int length = optionalLength.orElse(Integer.MAX_VALUE);

        T result = null;
        long offset = 0;
        try {
            result = mapSupplier.get();
            for (int idx = 0; idx < length; idx++) {
                offset = is.getCurrentOffset();
                Object key = keySerializer.read(context, is);
                Object value = valueSerializer.read(context, is);
                result.put((K) key, (V) value);
            }
        } catch (EOFException eofException) {
            if (optionalLength.isPresent() || offset != is.getCurrentOffset()) {
                throw new SerializationException("Unexpected end of stream", eofException);
            }
        }

        return result;
    }

    @Override
    public void write(SerializationContext context, BinaryOutputStream os, T obj) throws IOException, SerializationException {
        int length = sequenceLength == null ? VALUE_NOT_SET : sequenceLength.value();
        if (length != VALUE_NOT_SET && obj.size() != length) {
            throw new SerializationException("Actual array length doesn't match with given length");
        }

        if (sequenceLength != null && !NO_REFERENCE.equals(sequenceLength.ref())) {
            context.provideReferenceValue(sequenceLength.ref(), obj.size());
        }

        for (Map.Entry<K, V> entry : obj.entrySet()) {
            keySerializer.write(context, os, entry.getKey());
            valueSerializer.write(context, os, entry.getValue());
        }
    }
}
