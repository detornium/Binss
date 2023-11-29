package com.detornium.binss.serializers;

import com.detornium.binss.*;
import com.detornium.binss.annotations.SequenceLength;
import com.detornium.binss.annotations.SerializedBy;
import com.detornium.binss.io.BinaryInputStream;
import com.detornium.binss.io.BinaryOutputStream;
import com.detornium.binss.providers.SerializerProvider;

import java.io.EOFException;
import java.io.IOException;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.detornium.binss.annotations.SequenceLength.NO_REFERENCE;
import static com.detornium.binss.annotations.SequenceLength.VALUE_NOT_SET;

public class ArraySerializer<T> extends Serializer<T> {
    private Serializer<Object> elementSerializer;
    private SequenceLength sequenceLength;

    public ArraySerializer(SerializerProvider serializerProvider, Class<T> clazz) {
        this(serializerProvider, clazz, null);
    }

    public ArraySerializer(SerializerProvider serializerProvider, Class<T> clazz, Annotations annotations) {
        super(clazz);
        Annotations elementAnnotations = Optional.ofNullable(annotations).map(a -> new Annotations(a.getAnnotationsAnnotatedBy(SerializedBy.class))).orElse(null);
        sequenceLength = Optional.ofNullable(annotations).flatMap((a) -> a.getAnnotationByClass(SequenceLength.class)).orElse(null);
        elementSerializer = (Serializer<Object>) serializerProvider.provide(clazz.getComponentType(), elementAnnotations);
    }

    @Override
    public T read(DeserializationContext context, BinaryInputStream is) throws IOException, SerializationException {
        Optional<Integer> optionalLength = Optional.ofNullable(sequenceLength).flatMap(sl -> sl.value() != VALUE_NOT_SET ? Optional.of(sl.value()) : NO_REFERENCE.equals(sl.ref()) ? Optional.empty() : context.getReferenceValue(sl.ref(), Integer.class));
        return optionalLength.isPresent() ? readElements(context, is, optionalLength.get()) : readElements(context, is);
    }

    private T readElements(DeserializationContext context, BinaryInputStream is, int length) throws IOException {
        Object[] elements = (Object[]) Array.newInstance(getObjectClass().getComponentType(), length);
        for (int idx = 0; idx < length; idx++) {
            elements[idx] = elementSerializer.read(context, is);
        }

        return (T) elements;
    }

    private T readElements(DeserializationContext context, BinaryInputStream is) throws IOException {
        List<Object> elements = new ArrayList<>();
        try {
            while (true) {
                elements.add(elementSerializer.read(context, is));
            }
        } catch (EOFException e) {
            // TODO: check if content all content was mapped
        }

        return (T) elements.toArray();
    }

    @Override
    public void write(SerializationContext context, BinaryOutputStream os, T obj) throws IOException, SerializationException {
        int length = sequenceLength == null ? VALUE_NOT_SET : sequenceLength.value();
        if (length != VALUE_NOT_SET && ((Object[]) obj).length != length) {
            throw new SerializationException("Actual array length doesn't match with given length");
        }

        if (sequenceLength != null && !NO_REFERENCE.equals(sequenceLength.ref())) {
            context.provideReferenceValue(sequenceLength.ref(), ((Object[]) obj).length);
        }

        for (Object element : (Object[]) obj) {
            elementSerializer.write(context, os, element);
        }
    }
}
