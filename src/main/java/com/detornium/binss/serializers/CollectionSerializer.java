package com.detornium.binss.serializers;

import com.detornium.binss.*;
import com.detornium.binss.annotations.SequenceLength;
import com.detornium.binss.io.BinaryInputStream;
import com.detornium.binss.io.BinaryOutputStream;
import com.detornium.binss.providers.SerializerProvider;

import java.io.EOFException;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.*;
import java.util.function.Predicate;

import static com.detornium.binss.annotations.SequenceLength.NO_REFERENCE;
import static com.detornium.binss.annotations.SequenceLength.VALUE_NOT_SET;

public class CollectionSerializer<E, T extends Collection<E>> extends Serializer<T> {
    private Class<T> collectionClass;

    private Serializer<E> elementSerializer;
    private SequenceLength sequenceLength;

    public CollectionSerializer(SerializerProvider serializerProvider, Class<T> collectionClass, Class<E> elementClass) {
        this(serializerProvider, collectionClass, elementClass, null);
    }

    @SuppressWarnings("unchecked")
    public CollectionSerializer(SerializerProvider serializerProvider, Class<T> collectionClass, Class<E> elementClass, Annotations annotations) {
        super(collectionClass);

        if (collectionClass.isAssignableFrom(Set.class)) {
            this.collectionClass = (Class<T>) (Class<?>) LinkedHashSet.class;
        } else if (collectionClass.isAssignableFrom(List.class)) {
            this.collectionClass = (Class<T>) (Class<?>) ArrayList.class;
        } else {
            this.collectionClass = collectionClass;
        }


        sequenceLength = Optional.ofNullable(annotations).flatMap((a) -> a.getAnnotationByClass(SequenceLength.class)).orElse(null);
        Annotations elementAnnotations = Optional.ofNullable(annotations)
                .map(a -> new Annotations(a.getAnnotations(Predicate.not(SequenceLength.class::isInstance)))).orElse(null);

        elementSerializer = serializerProvider.provide(elementClass, elementAnnotations);
    }


    @Override
    public T read(DeserializationContext context, BinaryInputStream is) throws IOException, SerializationException {
        Optional<Integer> optionalLength = Optional.ofNullable(sequenceLength).flatMap(sl -> sl.value() != VALUE_NOT_SET ? Optional.of(sl.value()) : NO_REFERENCE.equals(sl.ref()) ? Optional.empty() : context.getReferenceValue(sl.ref(), Integer.class));
        Integer length = optionalLength.orElse(Integer.MAX_VALUE);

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
            if (length != null) {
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
