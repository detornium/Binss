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

package com.detornium.binss.io;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

public class TestBinaryInputOutputStreams {

    @Test
    public void testUnsignedByteReadWrite() throws IOException {
        Integer[] inData = IntStream.range(0, 255).boxed().toArray(Integer[]::new);
        Integer[] outData = new Integer[inData.length];

        testRangeReadWrite(inData, outData, BinaryOutputStream::writeUnsignedByte, BinaryInputStream::readUnsignedByte);
    }

    @Test
    public void testByteReadWrite() throws IOException {
        Byte[] inData = IntStream.range(Byte.MIN_VALUE, Byte.MAX_VALUE).boxed().map(Integer::byteValue).toArray(Byte[]::new);
        Byte[] outData = new Byte[inData.length];

        testRangeReadWrite(inData, outData, BinaryOutputStream::writeByte, BinaryInputStream::readByte);
    }

    @Test
    public void testUnsignedShortReadWrite() throws IOException {
        Integer[] inData = IntStream.range(0, 65535).boxed().toArray(Integer[]::new);
        Integer[] outData = new Integer[inData.length];

        testRangeReadWrite(inData, outData, BinaryOutputStream::writeUnsignedShort, BinaryInputStream::readUnsignedShort);
    }

    @Test
    public void testShortReadWrite() throws IOException {
        Short[] inData = IntStream.range(Short.MIN_VALUE, Short.MAX_VALUE).boxed().map(Integer::shortValue).toArray(Short[]::new);
        Short[] outData = new Short[inData.length];

        testRangeReadWrite(inData, outData, BinaryOutputStream::writeShort, BinaryInputStream::readShort);
    }

    @Test
    public void testLongReadWrite() throws IOException {
        Long[] inData = new Long[]{Long.MIN_VALUE, -1L, 0L, 1L, Long.MAX_VALUE};
        Long[] outData = new Long[inData.length];

        testRangeReadWrite(inData, outData, BinaryOutputStream::writeLong, BinaryInputStream::readLong);
    }

    @Test
    public void testFloatReadWrite() throws IOException {
        Float[] inData = new Float[]{Float.MIN_VALUE, -1.0f, 0.0f, 1.0f, (float) Math.PI, Float.MAX_VALUE};
        Float[] outData = new Float[inData.length];

        testRangeReadWrite(inData, outData, BinaryOutputStream::writeFloat, BinaryInputStream::readFloat);
    }

    @Test
    public void testDoubleReadWrite() throws IOException {
        Double[] inData = new Double[]{Double.MIN_VALUE, -1.0, 0.0, 1.0, Math.PI, Double.MAX_VALUE};
        Double[] outData = new Double[inData.length];

        testRangeReadWrite(inData, outData, BinaryOutputStream::writeDouble, BinaryInputStream::readDouble);
    }

    private <T> void testRangeReadWrite(T[] inData, T[] outData, WriteFunction<BinaryOutputStream, T> writeFunction, ReadFunction<BinaryInputStream, T> readFunction) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        try (BinaryOutputStream outputStream = new BinaryOutputStream(byteArrayOutputStream)) {
            for (T value : inData) {
                writeFunction.write(outputStream, value);
            }
        }

        ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(byteArrayOutputStream.toByteArray());
        try (BinaryInputStream inputStream = new BinaryInputStream(byteArrayInputStream)) {
            for (int pos = 0; pos < outData.length; pos++) {
                outData[pos] = readFunction.read(inputStream);
            }
        }

        assertArrayEquals(inData, outData);
    }

    @FunctionalInterface
    private interface WriteFunction<T, U> {
        void write(T t, U u) throws IOException;
    }

    @FunctionalInterface
    public interface ReadFunction<T, R> {
        R read(T t) throws IOException;
    }
}
