package com.detornium.binss.serializers;

import com.detornium.binss.AbstractTest;
import com.detornium.binss.Binss;
import com.detornium.binss.SerializationException;
import com.detornium.binss.annotations.*;
import lombok.Data;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Random;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class ArraySerializerTest extends AbstractTest {

    @Data
    public static class PrimitiveArrayTestData {
        @Order(0)
        @SequenceLength(3)
        private @NumberType(Type.UNSIGNED_INT) long[] longArray;

        @Order(1)
        @SequenceLength(3)
        private @NumberType(Type.UNSIGNED_SHORT) int[] intArray;

        @Order(2)
        @SequenceLength(3)
        private @NumberType(Type.SIGNED_SHORT) short[] shortArray;

        @Order(3)
        @SequenceLength(3)
        private @NumberType(Type.SIGNED_BYTE) byte[] byteArray;

        @Order(4)
        @SequenceLength(3)
        private @NumberType(Type.FLOAT) float[] floatArray;

        @Order(5)
        @SequenceLength(3)
        private @NumberType(Type.DOUBLE) double[] doubleArray;
    }

    @Test
    public void testPrimitiveArrays() throws IOException {
        PrimitiveArrayTestData input = new PrimitiveArrayTestData();
        input.setLongArray(new long[]{1, 2, 3});
        input.setIntArray(new int[]{1, 2, 3});
        input.setShortArray(new short[]{1, 2, 3});
        input.setByteArray(new byte[]{1, 2, 3});
        input.setFloatArray(new float[]{1, 2, 3});
        input.setDoubleArray(new double[]{1, 2, 3});

        Binss<PrimitiveArrayTestData> binss = new Binss<>(PrimitiveArrayTestData.class);
        PrimitiveArrayTestData actual = writeRead(binss, binss, input);

        assertNotNull(actual);

        assertEquals(input.getLongArray().length, actual.getLongArray().length);
        assertArrayEquals(input.getLongArray(), actual.getLongArray());

        assertEquals(input.getIntArray().length, actual.getIntArray().length);
        assertArrayEquals(input.getIntArray(), actual.getIntArray());

        assertEquals(input.getShortArray().length, actual.getShortArray().length);
        assertArrayEquals(input.getShortArray(), actual.getShortArray());

        assertEquals(input.getByteArray().length, actual.getByteArray().length);
        assertArrayEquals(input.getByteArray(), actual.getByteArray());

        assertEquals(input.getFloatArray().length, actual.getFloatArray().length);
        assertArrayEquals(input.getFloatArray(), actual.getFloatArray());

        assertEquals(input.getDoubleArray().length, actual.getDoubleArray().length);
        assertArrayEquals(input.getDoubleArray(), actual.getDoubleArray());
    }

    @Data
    public static class ObjectArrayTestData {
        @Order(0)
        @SequenceLength(3)
        private @NullTerminatedStringType(5) String[] objectsArrayTestData;
    }

    @Test
    public void testObjectArray() throws IOException {
        ObjectArrayTestData input = new ObjectArrayTestData();
        input.setObjectsArrayTestData(new String[]{"123a", "test", "4321"});

        Binss<ObjectArrayTestData> binss = new Binss<>(ObjectArrayTestData.class);
        ObjectArrayTestData actual = writeRead(binss, binss, input);

        assertNotNull(actual);

        assertEquals(input.getObjectsArrayTestData().length, actual.getObjectsArrayTestData().length);
        assertArrayEquals(input.getObjectsArrayTestData(), actual.getObjectsArrayTestData());
    }


    @Data
    public static class NoLengthSpecifiedPrimitiveLongData {
        @Order(0)
        private @NumberType(Type.SIGNED_LONG) long[] longArray;
    }

    @Test
    public void testNoLengthSpecifiedPrimitiveLongArray() throws IOException {
        int length = 3584;
        Random random = new Random();

        NoLengthSpecifiedPrimitiveLongData input = new NoLengthSpecifiedPrimitiveLongData();
        input.setLongArray(Stream.generate(random::nextLong).limit(length).mapToLong(Long::longValue).toArray());

        Binss<NoLengthSpecifiedPrimitiveLongData> binss = new Binss<>(NoLengthSpecifiedPrimitiveLongData.class);
        NoLengthSpecifiedPrimitiveLongData actual = writeRead(binss, binss, input);

        assertNotNull(actual);

        assertEquals(input.getLongArray().length, actual.getLongArray().length);
        assertArrayEquals(input.getLongArray(), actual.getLongArray());
    }

    @Data
    public static class NoLengthSpecifiedPrimitiveLongCorruptedData {
        @Order(0)
        private @NumberType(Type.SIGNED_LONG) long[] longArray;

        @Order(1)
        private @NumberType(Type.SIGNED_BYTE) byte byteValue = 123;
    }

    @Test
    public void testNoLengthSpecifiedPrimitiveLongArrayCorrupted() {
        int length = 10;
        Random random = new Random();

        NoLengthSpecifiedPrimitiveLongCorruptedData input = new NoLengthSpecifiedPrimitiveLongCorruptedData();
        input.setLongArray(Stream.generate(random::nextLong).limit(length).mapToLong(Long::longValue).toArray());

        Binss<NoLengthSpecifiedPrimitiveLongCorruptedData> binssWrite = new Binss<>(NoLengthSpecifiedPrimitiveLongCorruptedData.class);
        Binss<NoLengthSpecifiedPrimitiveLongData> binssRead = new Binss<>(NoLengthSpecifiedPrimitiveLongData.class);

        assertThrows(SerializationException.class, () -> writeRead(binssWrite, binssRead, input));
    }
}
