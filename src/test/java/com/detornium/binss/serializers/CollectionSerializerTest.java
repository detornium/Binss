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

public class CollectionSerializerTest extends AbstractTest {

    @Data
    public static class FixedLengthSequencesData {
        @Order(0)
        @SequenceLength(10)
        private List<@NumberType(Type.UNSIGNED_BYTE) Integer> testList;

        @Order(1)
        @SequenceLength(10)
        private Set<@NumberType(Type.UNSIGNED_BYTE) Integer> testSet;
    }

    @Test
    public void testFixedLengthSequences() throws IOException {
        FixedLengthSequencesData in = new FixedLengthSequencesData();
        in.setTestList(Arrays.asList(11, 12, 13, 14, 15, 16, 17, 18, 19, 20));
        in.setTestSet(new LinkedHashSet<>(Arrays.asList(21, 22, 23, 24, 24, 26, 27, 28, 29, 30, 31)));

        Binss<FixedLengthSequencesData> binss = new Binss<>(FixedLengthSequencesData.class);
        FixedLengthSequencesData out = writeRead(binss, binss, in);

        assertEquals(in.getTestList(), out.getTestList());
        assertEquals(in.getTestSet(), out.getTestSet());
    }

    @Data
    public static class SequenceWithLengthReferenceData {
        @Order(0)
        @RefPlaceholder("listSize")
        @NumberType(Type.UNSIGNED_SHORT)
        private Integer listSize;

        @Order(1)
        @NullTerminatedStringType(10)
        private String testString;

        @Order(2)
        @SequenceLength(ref = "listSize")
        private List<@NumberType(Type.UNSIGNED_BYTE) Integer> testList;
    }

    @Test
    public void testSequenceWithLengthReference() throws IOException {
        SequenceWithLengthReferenceData in = new SequenceWithLengthReferenceData();
        in.setTestString("ttt");
        in.setTestList(Arrays.asList(1, 2, 3, 4, 5, 6));

        Binss<SequenceWithLengthReferenceData> binss = new Binss<>(SequenceWithLengthReferenceData.class);
        SequenceWithLengthReferenceData out = writeRead(binss, binss, in);

        assertEquals(in.getTestList().size(), out.getListSize());
        assertEquals(in.getTestString(), out.getTestString());
        assertEquals(in.getTestList(), out.getTestList());
    }

    @Data
    public static class NoLengthSpecifiedCollectionData {
        @Order(0)
        private List<@NumberType(Type.SIGNED_INT) Integer> testList;
    }

    @Test
    public void testNoLengthSpecifiedCollection() throws IOException {
        NoLengthSpecifiedCollectionData in = new NoLengthSpecifiedCollectionData();
        in.setTestList(Arrays.asList(1, 2, 3, 4, 5, 6));

        Binss<NoLengthSpecifiedCollectionData> binss = new Binss<>(NoLengthSpecifiedCollectionData.class);
        NoLengthSpecifiedCollectionData out = writeRead(binss, binss, in);

        assertEquals(in.getTestList(), out.getTestList());
    }

    @Data
    public static class NoLengthSpecifiedCollectionCorruptedData {
        @Order(0)
        private List<@NumberType(Type.SIGNED_INT) Integer> testList;

        @Order(1)
        private @NumberType(Type.SIGNED_BYTE) byte byteValue = 123;
    }

    @Test
    public void testNoLengthSpecifiedCollectionCorrupted() {
        NoLengthSpecifiedCollectionCorruptedData in = new NoLengthSpecifiedCollectionCorruptedData();
        in.setTestList(Arrays.asList(1, 2, 3, 4, 5, 6));

        Binss<NoLengthSpecifiedCollectionCorruptedData> binssWrite = new Binss<>(NoLengthSpecifiedCollectionCorruptedData.class);
        Binss<NoLengthSpecifiedCollectionData> binssRead = new Binss<>(NoLengthSpecifiedCollectionData.class);

        assertThrows(SerializationException.class, () -> writeRead(binssWrite, binssRead, in));
    }

    public enum TestEnum {
        A, B, C, D, E, F, G, H, I, J
    }

    @Data
    public static class EnumSetData {
        @Order(0)
        private EnumSet<@EnumType(Type.SIGNED_BYTE) TestEnum> testEnumSet;
    }

    @Test
    public void testEnumSet() throws IOException {
        EnumSetData in = new EnumSetData();
        in.setTestEnumSet(EnumSet.of(TestEnum.A, TestEnum.B, TestEnum.C, TestEnum.D, TestEnum.E));

        Binss<EnumSetData> binss = new Binss<>(EnumSetData.class);
        EnumSetData out = writeRead(binss, binss, in);

        assertNotNull(out.getTestEnumSet());
        assertThat(out.getTestEnumSet(), instanceOf(EnumSet.class));
        assertEquals(in.getTestEnumSet(), out.getTestEnumSet());
    }

    @Data
    public static class ComputedLengthCollectionData {
        @Order(0)
        @RefPlaceholder(value = "n", type = RefPlaceholder.Type.VALUE)
        private @NumberType(Type.UNSIGNED_SHORT) int n;

        @Order(1)
        @RefPlaceholder(value = "j", type = RefPlaceholder.Type.VALUE)
        private @NumberType(Type.UNSIGNED_SHORT) int j;

        @Order(2)
        @SequenceLength(expression = "n * j")
        private List<@NumberType(Type.UNSIGNED_BYTE) Integer> testList;
    }

    @Test
    public void testComputedLengthCollection() throws IOException {
        ComputedLengthCollectionData in = new ComputedLengthCollectionData();
        in.setN(3);
        in.setJ(2);
        in.setTestList(Arrays.asList(1, 2, 3, 4, 5, 6));

        Binss<ComputedLengthCollectionData> binss = new Binss<>(ComputedLengthCollectionData.class);
        ComputedLengthCollectionData out = writeRead(binss, binss, in);

        assertEquals(in.getTestList().size(), out.getTestList().size());
        assertEquals(in.getTestList(), out.getTestList());
    }

    @Test
    public void testWriteComputedLengthDiffersFromActual() {
        ComputedLengthCollectionData in = new ComputedLengthCollectionData();
        in.setN(2);
        in.setJ(2);
        in.setTestList(Arrays.asList(1, 2, 3, 4, 5, 6));

        assertThrows(SerializationException.class, () -> {
            Binss<ComputedLengthCollectionData> binssWrite = new Binss<>(ComputedLengthCollectionData.class);
            writeRead(binssWrite, null, in);
        });
    }
}
