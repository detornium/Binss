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
import java.util.*;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.jupiter.api.Assertions.*;

public class MapSerializerTest extends AbstractTest {

    @Data
    public static final class SimpleMapData {
        @Order(0)
        @RefPlaceholder("size")
        @NumberType(Type.SIGNED_INT)
        private Integer size;

        @Order(1)
        @SequenceLength(ref = "size")
        private Map<@NullTerminatedStringType(20) String, @NumberType(Type.SIGNED_INT) Integer> map;
    }

    @Test
    public void testSimpleMap() throws IOException {
        SimpleMapData input = new SimpleMapData();
        input.setMap(Map.of("key1", 123, "key2", 456));

        Binss<SimpleMapData> binss = new Binss<>(SimpleMapData.class);
        SimpleMapData actual = writeRead(binss, binss, input);

        assertNotNull(actual);
        assertEquals(2, actual.getSize());
        assertNotNull(actual.getMap());
        assertThat(actual.getMap(), instanceOf(LinkedHashMap.class));
        assertEquals(2, actual.getMap().size());
        assertEquals(123, actual.getMap().get("key1"));
        assertEquals(456, actual.getMap().get("key2"));
    }

    @Data
    public static final class SortedMapData {
        @Order(0)
        @RefPlaceholder("size")
        @NumberType(Type.SIGNED_INT)
        private Integer size;

        @Order(1)
        @SequenceLength(ref = "size")
        private SortedMap<@NullTerminatedStringType(20) String, @NumberType(Type.SIGNED_INT) Integer> map;
    }

    @Test
    public void testSortedMap() throws IOException {
        SortedMapData input = new SortedMapData();
        input.setMap(new TreeMap<>(Map.of("key2", 456, "key3", 789, "key1", 123)));

        Binss<SortedMapData> binss = new Binss<>(SortedMapData.class);
        SortedMapData actual = writeRead(binss, binss, input);

        assertNotNull(actual);
        assertEquals(3, actual.getSize());
        assertNotNull(actual.getMap());
        assertThat(actual.getMap(), instanceOf(TreeMap.class));
        assertEquals(3, actual.getMap().size());
        assertEquals(123, actual.getMap().get("key1"));
        assertEquals(456, actual.getMap().get("key2"));
        assertEquals(789, actual.getMap().get("key3"));
    }

    @Data
    public static final class SpecificMapData {
        @Order(0)
        @RefPlaceholder("size")
        @NumberType(Type.SIGNED_INT)
        private Integer size;

        @Order(1)
        @SequenceLength(ref = "size")
        private HashMap<@NullTerminatedStringType(20) String, @NumberType(Type.SIGNED_INT) Integer> map;
    }

    @Test
    public void testSpecificMap() throws IOException {
        SpecificMapData input = new SpecificMapData();
        input.setMap(new HashMap<>(Map.of("key2", 456, "key3", 789, "key1", 123)));

        Binss<SpecificMapData> binss = new Binss<>(SpecificMapData.class);
        SpecificMapData actual = writeRead(binss, binss, input);

        assertNotNull(actual);
        assertEquals(3, actual.getSize());
        assertNotNull(actual.getMap());
        assertThat(actual.getMap(), instanceOf(HashMap.class));
        assertEquals(3, actual.getMap().size());
        assertEquals(123, actual.getMap().get("key1"));
        assertEquals(456, actual.getMap().get("key2"));
        assertEquals(789, actual.getMap().get("key3"));
    }

    @Data
    public static final class NoLengthSpecifiedMapData {
        @Order(0)
        private Map<@NullTerminatedStringType(20) String, @NumberType(Type.SIGNED_INT) Integer> map;
    }


    @Test
    public void testNoLengthSpecifiedMap() throws IOException {
        NoLengthSpecifiedMapData input = new NoLengthSpecifiedMapData();
        input.setMap(new HashMap<>(Map.of("key2", 456, "key3", 789, "key1", 123)));

        Binss<NoLengthSpecifiedMapData> binss = new Binss<>(NoLengthSpecifiedMapData.class);
        NoLengthSpecifiedMapData actual = writeRead(binss, binss, input);

        assertNotNull(actual);
        assertNotNull(actual.getMap());
        assertThat(actual.getMap(), instanceOf(HashMap.class));
        assertEquals(3, actual.getMap().size());
        assertEquals(123, actual.getMap().get("key1"));
        assertEquals(456, actual.getMap().get("key2"));
        assertEquals(789, actual.getMap().get("key3"));
    }

    @Data
    public static final class NoLengthSpecifiedMapCorruptedData {
        @Order(0)
        private Map<@NullTerminatedStringType(20) String, @NumberType(Type.SIGNED_INT) Integer> map;

        @Order(1)
        private @NumberType(Type.SIGNED_BYTE) byte byteValue = 123;
    }

    @Test
    public void testNoLengthSpecifiedMapCorrupted() {
        NoLengthSpecifiedMapCorruptedData input = new NoLengthSpecifiedMapCorruptedData();
        input.setMap(new HashMap<>(Map.of("key2", 456, "key3", 789, "key1", 123)));

        Binss<NoLengthSpecifiedMapCorruptedData> binssWrite = new Binss<>(NoLengthSpecifiedMapCorruptedData.class);
        Binss<NoLengthSpecifiedMapData> binssRead = new Binss<>(NoLengthSpecifiedMapData.class);

        assertThrows(SerializationException.class, () -> writeRead(binssWrite, binssRead, input));
    }

    public enum TestEnum {
        A, B, C, D, E, F, G, H, I, J
    }

    @Data
    public static class EnumMapData {
        @Order(0)
        private EnumMap<@EnumType(Type.SIGNED_BYTE) TestEnum, @NumberType(Type.SIGNED_INT) Integer> map;
    }

    @Test
    public void testEnumMap() throws IOException {
        EnumMapData input = new EnumMapData();
        input.setMap(new EnumMap<>(Map.of(TestEnum.A, 123, TestEnum.B, 456, TestEnum.C, 789)));

        Binss<EnumMapData> binss = new Binss<>(EnumMapData.class);
        EnumMapData actual = writeRead(binss, binss, input);

        assertNotNull(actual);
        assertNotNull(actual.getMap());
        assertThat(actual.getMap(), instanceOf(EnumMap.class));
        assertEquals(3, actual.getMap().size());
        assertEquals(123, actual.getMap().get(TestEnum.A));
        assertEquals(456, actual.getMap().get(TestEnum.B));
        assertEquals(789, actual.getMap().get(TestEnum.C));
    }

    @Data
    public static class ComputedLengthMapData {
        @Order(0)
        @RefPlaceholder(value = "n", type = RefPlaceholder.Type.VALUE)
        private @NumberType(Type.UNSIGNED_SHORT) int n;

        @Order(1)
        @RefPlaceholder(value = "j", type = RefPlaceholder.Type.VALUE)
        private @NumberType(Type.UNSIGNED_SHORT) int j;

        @Order(2)
        @SequenceLength(expression = "n * j")
        private Map<@NumberType(Type.UNSIGNED_BYTE) Integer, @NumberType(Type.UNSIGNED_BYTE) Integer> testMap;
    }

    @Test
    public void testComputedLengthMap() throws IOException {
        ComputedLengthMapData in = new ComputedLengthMapData();
        in.setN(3);
        in.setJ(2);
        in.setTestMap(Map.of(
                1, 2,
                2, 3,
                3, 4,
                4, 5,
                5, 6,
                6, 7));

        Binss<ComputedLengthMapData> binss = new Binss<>(ComputedLengthMapData.class);
        ComputedLengthMapData out = writeRead(binss, binss, in);

        assertEquals(in.getTestMap().size(), out.getTestMap().size());
        assertEquals(in.getTestMap(), out.getTestMap());
    }

    @Test
    public void testWriteComputedLengthDiffersFromActual() {
        ComputedLengthMapData in = new ComputedLengthMapData();
        in.setN(2);
        in.setJ(2);
        in.setTestMap(Map.of(
                1, 2,
                2, 3,
                3, 4,
                4, 5,
                5, 6,
                6, 7));

        assertThrows(SerializationException.class, () -> {
            Binss<ComputedLengthMapData> binssWrite = new Binss<>(ComputedLengthMapData.class);
            writeRead(binssWrite, null, in);
        });
    }

}
