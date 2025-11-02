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
import com.detornium.binss.annotations.*;
import lombok.Data;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

public class RawDataSerializerTest extends AbstractTest {

    @Data
    public static class SimpleRawDataTestData {
        @Order(0)
        private byte @RawData(length = 100) [] rawData;
    }

    @Test
    public void testSimpleRawData() throws IOException {
        SimpleRawDataTestData input = new SimpleRawDataTestData();
        input.setRawData(new byte[100]);
        new Random().nextBytes(input.getRawData());

        Binss<SimpleRawDataTestData> binss = new Binss<>(SimpleRawDataTestData.class);
        SimpleRawDataTestData actual = writeRead(binss, binss, input);

        assertNotNull(actual);
        assertArrayEquals(input.getRawData(), actual.getRawData());
    }

    @Data
    public static class NoLengthSpecifiedRawDataTestData {
        @Order(0)
        private byte @RawData() [] rawData;
    }

    @Test
    public void NoLengthSpecifiedRawData() throws IOException {
        NoLengthSpecifiedRawDataTestData input = new NoLengthSpecifiedRawDataTestData();
        input.setRawData(new byte[50]);
        new Random().nextBytes(input.getRawData());

        Binss<NoLengthSpecifiedRawDataTestData> binss = new Binss<>(NoLengthSpecifiedRawDataTestData.class);
        NoLengthSpecifiedRawDataTestData actual = writeRead(binss, binss, input);

        assertNotNull(actual);
        assertArrayEquals(input.getRawData(), actual.getRawData());
    }

    @Data
    public static class LengthReferenceRawDataTestData {
        @Order(0)
        @RefPlaceholder("length")
        @NumberType(Type.UNSIGNED_SHORT)
        private int length;

        @Order(1)
        private byte @RawData(lengthRef = "length") [] rawData;

        @Order(2)
        private @NullTerminatedStringType(10) String additionalData;
    }

    @Test
    public void testLengthReferenceRawData() throws IOException {
        LengthReferenceRawDataTestData input = new LengthReferenceRawDataTestData();
        input.setRawData(new byte[100]);
        new Random().nextBytes(input.getRawData());
        input.setAdditionalData("test");

        Binss<LengthReferenceRawDataTestData> binss = new Binss<>(LengthReferenceRawDataTestData.class);
        LengthReferenceRawDataTestData actual = writeRead(binss, binss, input);

        assertNotNull(actual);
        assertArrayEquals(input.getRawData(), actual.getRawData());
        assertEquals(input.getAdditionalData(), actual.getAdditionalData());
    }

}