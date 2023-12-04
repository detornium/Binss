package com.detornium.binss.serializers;

import com.detornium.binss.*;
import com.detornium.binss.annotations.SequenceLength;
import com.detornium.binss.io.BinaryInputStream;
import com.detornium.binss.io.BinaryOutputStream;

import java.io.EOFException;
import java.io.IOException;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.detornium.binss.annotations.SequenceLength.NO_REFERENCE;
import static com.detornium.binss.annotations.SequenceLength.VALUE_NOT_SET;

public class ArraySerializer<E> extends Serializer<E[]> {
    private final Serializer<E> componentSerializer;
    private final SequenceLength sequenceLength;

    private final Class<E> componentClass;

    public ArraySerializer(BinssContext context, AnnotatedClass<E[]> annotatedClass) {
        super(annotatedClass.getType());

        sequenceLength = annotatedClass.getAnnotationByClass(SequenceLength.class).orElse(null);

        AnnotatedClass<E> componentAnnotatedClass = annotatedClass.getElementsClass(0);
        componentClass = componentAnnotatedClass.getType();
        componentSerializer = context.getSerializerProvider().provide(componentAnnotatedClass);
    }

    @Override
    public E[] read(DeserializationContext context, BinaryInputStream is) throws IOException, SerializationException {
        Optional<Integer> optionalLength = Optional.ofNullable(sequenceLength).flatMap(sl -> sl.value() != VALUE_NOT_SET ? Optional.of(sl.value()) : NO_REFERENCE.equals(sl.ref()) ? Optional.empty() : context.getReferenceValue(sl.ref(), Integer.class));
        return optionalLength.isPresent() ? readElements(context, is, optionalLength.get()) : readElements(context, is);
    }

    private E[] readElements(DeserializationContext context, BinaryInputStream is, int length) throws IOException {
        E[] elements = (E[]) Array.newInstance(componentClass, length);
        for (int idx = 0; idx < length; idx++) {
            elements[idx] = componentSerializer.read(context, is);
        }

        return elements;
    }

    private E[] readElements(DeserializationContext context, BinaryInputStream is) throws IOException {
        List<E> elements = new ArrayList<>();
        try {
            while (true) {
                elements.add(componentSerializer.read(context, is));
            }
        } catch (EOFException e) {
            // TODO: check if content all content was mapped
        }

        return (E[]) elements.toArray();
    }

    @Override
    public void write(SerializationContext context, BinaryOutputStream os, E[] obj) throws IOException, SerializationException {
        int length = sequenceLength == null ? VALUE_NOT_SET : sequenceLength.value();
        if (length != VALUE_NOT_SET && obj.length != length) {
            throw new SerializationException("Actual array length doesn't match with given length");
        }

        if (sequenceLength != null && !NO_REFERENCE.equals(sequenceLength.ref())) {
            context.provideReferenceValue(sequenceLength.ref(), obj.length);
        }

        for (E element : obj) {
            componentSerializer.write(context, os, element);
        }
    }
}
