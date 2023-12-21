package com.detornium.binss.serializers;

import com.detornium.binss.*;
import com.detornium.binss.annotations.SequenceLength;
import com.detornium.binss.io.BinaryInputStream;
import com.detornium.binss.io.BinaryOutputStream;

import java.io.EOFException;
import java.io.IOException;
import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.Optional;
import java.util.function.Function;

import static com.detornium.binss.annotations.SequenceLength.NO_REFERENCE;
import static com.detornium.binss.annotations.SequenceLength.VALUE_NOT_SET;

public class ArraySerializer extends AbstractSerializer<Object> {
    private static final int UNKNOWN_READ_INC_SIZE = 1024;

    private final SequenceLength sequenceLength;

    private final Class<?> componentClass;
    private final Serializer<Object> componentSerializer;

    private final ArrayReadFunction readFunction;
    private final ArrayWriteFunction writeFunction;
    private final Function<Object, Integer> arrayLengthFunction;

    public ArraySerializer(BinssContext context, AnnotatedClass<Object> annotatedClass) {
        super(annotatedClass.getType());

        sequenceLength = annotatedClass.getAnnotationByClass(SequenceLength.class).orElse(null);

        AnnotatedClass<Object> componentAnnotatedClass = annotatedClass.getElementsClass(0);
        componentClass = componentAnnotatedClass.getType();
        componentSerializer = context.getSerializerProvider().provide(componentAnnotatedClass);

        if (sequenceLength != null && componentSerializer instanceof BatchSerializer batchSerializer) {
            readFunction = batchSerializer::batchRead;
            writeFunction = batchSerializer::batchWrite;
        } else if (componentClass.equals(byte.class)) {
            readFunction = this::readBytes;
            writeFunction = this::writeBytes;
        } else if (componentClass.equals(short.class)) {
            readFunction = this::readShorts;
            writeFunction = this::writeShorts;
        } else if (componentClass.equals(int.class)) {
            readFunction = this::readInts;
            writeFunction = this::writeInts;
        } else if (componentClass.equals(long.class)) {
            readFunction = this::readLongs;
            writeFunction = this::writeLongs;
        } else if (componentClass.equals(float.class)) {
            readFunction = this::readFloats;
            writeFunction = this::writeFloats;
        } else if (componentClass.equals(double.class)) {
            readFunction = this::readDoubles;
            writeFunction = this::writeDoubles;
        } else {
            readFunction = this::readObjects;
            writeFunction = this::writeObjects;
        }

        if (componentClass.equals(byte.class)) {
            arrayLengthFunction = obj -> ((byte[]) obj).length;
        } else if (componentClass.equals(short.class)) {
            arrayLengthFunction = obj -> ((short[]) obj).length;
        } else if (componentClass.equals(int.class)) {
            arrayLengthFunction = obj -> ((int[]) obj).length;
        } else if (componentClass.equals(long.class)) {
            arrayLengthFunction = obj -> ((long[]) obj).length;
        } else if (componentClass.equals(float.class)) {
            arrayLengthFunction = obj -> ((float[]) obj).length;
        } else if (componentClass.equals(double.class)) {
            arrayLengthFunction = obj -> ((double[]) obj).length;
        } else {
            arrayLengthFunction = obj -> ((Object[]) obj).length;
        }
    }

    @Override
    public Object read(DeserializationContext context, BinaryInputStream is) throws IOException, SerializationException {
        Optional<Integer> optionalLength = Optional.ofNullable(sequenceLength).flatMap(sl -> sl.value() != VALUE_NOT_SET ? Optional.of(sl.value()) : NO_REFERENCE.equals(sl.ref()) ? Optional.empty() : context.getReferenceValue(sl.ref(), Integer.class));
        return readFunction.read(context, is, optionalLength.orElse(null));
    }

    private Object readLongs(DeserializationContext context, BinaryInputStream inputStream, Integer length) throws IOException {
        return readElements(context, inputStream, length,
                long[]::new,
                (c, is, array, idx) -> ((long[]) array)[idx] = (long) componentSerializer.read(c, is),
                (array, from, to) -> Arrays.copyOfRange((long[]) array, from, to));
    }

    private Object readInts(DeserializationContext context, BinaryInputStream inputStream, Integer length) throws IOException {
        return readElements(context, inputStream, length,
                int[]::new,
                (c, is, array, idx) -> ((int[]) array)[idx] = (int) componentSerializer.read(c, is),
                (array, from, to) -> Arrays.copyOfRange((int[]) array, from, to));
    }

    private Object readShorts(DeserializationContext context, BinaryInputStream inputStream, Integer length) throws IOException {
        return readElements(context, inputStream, length,
                short[]::new,
                (c, is, array, idx) -> ((short[]) array)[idx] = (short) componentSerializer.read(c, is),
                (array, from, to) -> Arrays.copyOfRange((short[]) array, from, to));
    }

    private Object readBytes(DeserializationContext context, BinaryInputStream inputStream, Integer length) throws IOException {
        return readElements(context, inputStream, length,
                byte[]::new,
                (c, is, array, idx) -> ((byte[]) array)[idx] = (byte) componentSerializer.read(c, is),
                (array, from, to) -> Arrays.copyOfRange((byte[]) array, from, to));
    }

    private Object readFloats(DeserializationContext context, BinaryInputStream inputStream, Integer length) throws IOException {
        return readElements(context, inputStream, length,
                float[]::new,
                (c, is, array, idx) -> ((float[]) array)[idx] = (float) componentSerializer.read(c, is),
                (array, from, to) -> Arrays.copyOfRange((float[]) array, from, to));
    }

    private Object readDoubles(DeserializationContext context, BinaryInputStream inputStream, Integer length) throws IOException {
        return readElements(context, inputStream, length,
                double[]::new,
                (c, is, array, idx) -> ((double[]) array)[idx] = (double) componentSerializer.read(c, is),
                (array, from, to) -> Arrays.copyOfRange((double[]) array, from, to));
    }

    private Object readObjects(DeserializationContext context, BinaryInputStream inputStream, Integer length) throws IOException {
        return readElements(context, inputStream, length,
                (size) -> Array.newInstance(componentClass, size),
                (c, is, array, idx) -> ((Object[]) array)[idx] = componentSerializer.read(c, is),
                (array, from, to) -> Arrays.copyOfRange((Object[]) array, from, to));
    }

    private Object readElements(DeserializationContext context, BinaryInputStream is, Integer length,
                                ArrayFactory arrayFactory,
                                ArrayElementReadFunction elementReadFunction,
                                ArrayCopyFunction arrayCopyFunction) throws IOException {

        if (length == null) {
            return readElements(context, is, arrayFactory, elementReadFunction, arrayCopyFunction);
        } else {
            Object elements = arrayFactory.create(length);
            for (int idx = 0; idx < length; idx++) {
                elementReadFunction.read(context, is, elements, idx);
            }

            return elements;
        }
    }

    private Object readElements(DeserializationContext context, BinaryInputStream is,
                                ArrayFactory arrayFactory,
                                ArrayElementReadFunction elementReadFunction,
                                ArrayCopyFunction arrayCopyFunction) throws IOException {

        int bufferSize = UNKNOWN_READ_INC_SIZE;
        Object elements = arrayFactory.create(UNKNOWN_READ_INC_SIZE);

        long offset = 0;
        int idx = 0;
        try {
            for (idx = 0; idx < Integer.MAX_VALUE; idx++) {
                if (idx == bufferSize) {
                    bufferSize += UNKNOWN_READ_INC_SIZE;
                    elements = arrayCopyFunction.copyOfRange(elements, 0, bufferSize);
                }
                offset = is.getCurrentOffset();
                elementReadFunction.read(context, is, elements, idx);
            }
        } catch (EOFException e) {
            if (offset != is.getCurrentOffset()) {
                throw new SerializationException("Unexpected end of stream", e);
            }
        }

        return arrayCopyFunction.copyOfRange(elements, 0, idx);
    }

    @Override
    public void write(SerializationContext context, BinaryOutputStream os, Object obj) throws IOException, SerializationException {
        int length = sequenceLength == null ? VALUE_NOT_SET : sequenceLength.value();
        if (length != VALUE_NOT_SET && arrayLengthFunction.apply(obj) != length) {
            throw new SerializationException("Actual array length doesn't match with given length");
        }

        if (sequenceLength != null && !NO_REFERENCE.equals(sequenceLength.ref())) {
            context.provideReferenceValue(sequenceLength.ref(), arrayLengthFunction.apply(obj));
        }

        writeFunction.write(context, os, obj);
    }

    private void writeObjects(SerializationContext context, BinaryOutputStream os, Object obj) throws IOException {
        for (Object element : (Object[]) obj) {
            componentSerializer.write(context, os, element);
        }
    }

    private void writeLongs(SerializationContext context, BinaryOutputStream os, Object obj) throws IOException {
        for (long element : (long[]) obj) {
            componentSerializer.write(context, os, element);
        }
    }

    private void writeInts(SerializationContext context, BinaryOutputStream os, Object obj) throws IOException {
        for (int element : (int[]) obj) {
            componentSerializer.write(context, os, element);
        }
    }

    private void writeShorts(SerializationContext context, BinaryOutputStream os, Object obj) throws IOException {
        for (short element : (short[]) obj) {
            componentSerializer.write(context, os, element);
        }
    }

    private void writeBytes(SerializationContext context, BinaryOutputStream os, Object obj) throws IOException {
        for (byte element : (byte[]) obj) {
            componentSerializer.write(context, os, element);
        }
    }

    private void writeFloats(SerializationContext context, BinaryOutputStream os, Object obj) throws IOException {
        for (float element : (float[]) obj) {
            componentSerializer.write(context, os, element);
        }
    }

    private void writeDoubles(SerializationContext context, BinaryOutputStream os, Object obj) throws IOException {
        for (double element : (double[]) obj) {
            componentSerializer.write(context, os, element);
        }
    }

    @FunctionalInterface
    private interface ArrayFactory {
        Object create(int length);
    }

    @FunctionalInterface
    private interface ArrayElementReadFunction {
        void read(DeserializationContext context, BinaryInputStream is, Object array, int idx) throws IOException;
    }

    @FunctionalInterface
    private interface ArrayCopyFunction {
        Object copyOfRange(Object array, int from, int to);
    }

    @FunctionalInterface
    private interface ArrayReadFunction {
        Object read(DeserializationContext context, BinaryInputStream is, Integer length) throws IOException;
    }

    @FunctionalInterface
    private interface ArrayWriteFunction {
        void write(SerializationContext context, BinaryOutputStream os, Object obj) throws IOException;
    }

}
