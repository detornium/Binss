/*
 * Copyright 2025 Taras Semaniv
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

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
        private @NumberType(Type.UNSIGNED_INT) long @SequenceLength(3) [] longArray;

        @Order(1)
        private @NumberType(Type.UNSIGNED_SHORT) int @SequenceLength(3) [] intArray;

        @Order(2)
        private @NumberType(Type.SIGNED_SHORT) short @SequenceLength(3) [] shortArray;

        @Order(3)
        private @NumberType(Type.SIGNED_BYTE) byte @SequenceLength(3) [] byteArray;

        @Order(4)
        private @NumberType(Type.FLOAT) float @SequenceLength(3) [] floatArray;

        @Order(5)
        private @NumberType(Type.DOUBLE) double @SequenceLength(3) [] doubleArray;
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
        private @NullTerminatedStringType(5) String @SequenceLength(3) [] objectsArrayTestData;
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

    @Data
    public static class ArrayConversionData {
        @Order(0)
        private @NumberType(Type.SIGNED_INT) long @SequenceLength(3) [] signedIntLongArray;

        @Order(1)
        private @NumberType(Type.SIGNED_INT) Long @SequenceLength(3) [] signedLongObjectArray;

        @Order(2)
        private @NumberType(value = Type.STRING, length = 5) byte @SequenceLength(3) [] byteToStringArray;

        @Order(3)
        private @NumberType(value = Type.STRING, length = 5) Byte @SequenceLength(3) [] byteObjectToStringArray;
    }

    @Test
    public void testArrayConversion() throws IOException {
        ArrayConversionData input = new ArrayConversionData();
        input.setSignedIntLongArray(new long[]{1, 2, 3});
        input.setSignedLongObjectArray(new Long[]{1L, 2L, 3L});
        input.setByteToStringArray(new byte[]{'1', '2', '3'});
        input.setByteObjectToStringArray(new Byte[]{'1', '2', '3'});

        Binss<ArrayConversionData> binss = new Binss<>(ArrayConversionData.class);
        ArrayConversionData actual = writeRead(binss, binss, input);

        assertNotNull(actual);

        assertEquals(input.getSignedIntLongArray().length, actual.getSignedIntLongArray().length);
        assertArrayEquals(input.getSignedIntLongArray(), actual.getSignedIntLongArray());

        assertEquals(input.getSignedLongObjectArray().length, actual.getSignedLongObjectArray().length);
        assertArrayEquals(input.getSignedLongObjectArray(), actual.getSignedLongObjectArray());

        assertEquals(input.getByteToStringArray().length, actual.getByteToStringArray().length);
        assertArrayEquals(input.getByteToStringArray(), actual.getByteToStringArray());

        assertEquals(input.getByteObjectToStringArray().length, actual.getByteObjectToStringArray().length);
        assertArrayEquals(input.getByteObjectToStringArray(), actual.getByteObjectToStringArray());
    }

    @Data
    public static class ComputedLengthArrayData {
        @Order(0)
        @RefPlaceholder(value = "n", type = RefPlaceholder.Type.VALUE)
        private @NumberType(Type.UNSIGNED_SHORT) int n;

        @Order(1)
        @RefPlaceholder(value = "j", type = RefPlaceholder.Type.VALUE)
        private @NumberType(Type.UNSIGNED_SHORT) int j;

        @Order(2)
        private @NumberType(Type.UNSIGNED_BYTE) Integer @SequenceLength(expression = "n * j") [] testArray;
    }

    @Test
    public void testComputedLengthArray() throws IOException {
        ComputedLengthArrayData in = new ComputedLengthArrayData();
        in.setN(3);
        in.setJ(2);
        in.setTestArray(new Integer[]{1, 2, 3, 4, 5, 6});

        Binss<ComputedLengthArrayData> binss = new Binss<>(ComputedLengthArrayData.class);
        ComputedLengthArrayData out = writeRead(binss, binss, in);

        assertEquals(in.getTestArray().length, out.getTestArray().length);
        assertArrayEquals(in.getTestArray(), out.getTestArray());
    }

    @Test
    public void testWriteComputedLengthDiffersFromActual() {
        ComputedLengthArrayData in = new ComputedLengthArrayData();
        in.setN(2);
        in.setJ(2);
        in.setTestArray(new Integer[]{1, 2, 3, 4, 5, 6});

        assertThrows(SerializationException.class, () -> {
            Binss<ComputedLengthArrayData> binssWrite = new Binss<>(ComputedLengthArrayData.class);
            writeRead(binssWrite, null, in);
        });
    }
}
