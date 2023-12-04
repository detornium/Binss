package com.detornium.binss.serializers;

import com.detornium.binss.*;
import com.detornium.binss.annotations.SequenceLength;
import com.detornium.binss.io.BinaryInputStream;
import com.detornium.binss.io.BinaryOutputStream;

import java.io.EOFException;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.*;

import static com.detornium.binss.annotations.SequenceLength.NO_REFERENCE;
import static com.detornium.binss.annotations.SequenceLength.VALUE_NOT_SET;

public class CollectionSerializer<E, T extends Collection<E>> extends Serializer<T> {
    private final Class<T> collectionClass;

    private final Serializer<E> elementSerializer;
    private final SequenceLength sequenceLength;

    @SuppressWarnings("unchecked")
    public CollectionSerializer(BinssContext context, AnnotatedClass<T> annotatedClass) {
        super(annotatedClass.getType());

        if (annotatedClass.getType().isAssignableFrom(Set.class)) {
            this.collectionClass = (Class<T>) (Class<?>) LinkedHashSet.class;
        } else if (annotatedClass.getType().isAssignableFrom(List.class)) {
            this.collectionClass = (Class<T>) (Class<?>) ArrayList.class;
        } else {
            this.collectionClass = annotatedClass.getType();
        }


        sequenceLength = annotatedClass.getAnnotationByClass(SequenceLength.class).orElse(null);

        AnnotatedClass<E> elementAnnotatedClass = annotatedClass.getElementsClass(0);
        elementSerializer = context.getSerializerProvider().provide(elementAnnotatedClass);
    }


    @Override
    public T read(DeserializationContext context, BinaryInputStream is) throws IOException, SerializationException {
        Optional<Integer> optionalLength = Optional.ofNullable(sequenceLength).flatMap(sl -> sl.value() != VALUE_NOT_SET ? Optional.of(sl.value()) : NO_REFERENCE.equals(sl.ref()) ? Optional.empty() : context.getReferenceValue(sl.ref(), Integer.class));
        int length = optionalLength.orElse(Integer.MAX_VALUE);

        T result = null;
        try {
            result = collectionClass.getConstructor().newInstance();
            for (int idx = 0; idx < length; idx++) {
                result.add(elementSerializer.read(context, is));
            }
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException |
                 NoSuchMethodException e) {
            throw new SerializationException(e);
        } catch (EOFException eofException) {
            if (optionalLength.isPresent()) {
                throw eofException;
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

        for (E element : obj) {
            elementSerializer.write(context, os, element);
        }
    }
}
