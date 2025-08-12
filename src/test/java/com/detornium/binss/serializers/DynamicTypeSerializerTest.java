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

import com.detornium.binss.Binss;
import com.detornium.binss.annotations.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class DynamicTypeSerializerTest {

    @Test
    public void testChunks() throws IOException {
        TestList actual = null;
        TestList input = new TestList();

        input.setChunks(List.of(
                new Chunk(new ChunkInfo("Chunk 1", ChunkType.A), new AChunk("A data"), null, null),
                new Chunk(new ChunkInfo("Chunk 2", ChunkType.B), null, new BChunk(123), null),
                new Chunk(new ChunkInfo("Chunk 3", ChunkType.C), null, null, new CChunk(CTypeData.B))
        ));

        Binss<TestList> binss = new Binss<>(TestList.class);

        byte[] output;

        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            binss.serialize(os, input);
            output = os.toByteArray();
        }

        assertNotNull(output);
        assertThat(output.length, greaterThan(0));

        try (ByteArrayInputStream is = new ByteArrayInputStream(output)) {
            actual = binss.deserialize(is);
        }

        assertNotNull(actual);

        assertEquals(3, actual.getChunksCount());

        List<Chunk> actualChunks = actual.getChunks();
        assertNotNull(actualChunks);
        assertEquals(3, actualChunks.size());

        Chunk actualChunk1 = actualChunks.get(0);
        assertNotNull(actualChunk1);
        assertEquals("Chunk 1", actualChunk1.getChunkInfo().getName());
        assertEquals(ChunkType.A, actualChunk1.getChunkInfo().getChunkType());
        assertEquals("A data", actualChunk1.getAChunk().getAData());

        Chunk actualChunk2 = actualChunks.get(1);
        assertNotNull(actualChunk2);
        assertEquals("Chunk 2", actualChunk2.getChunkInfo().getName());
        assertEquals(ChunkType.B, actualChunk2.getChunkInfo().getChunkType());
        assertEquals(123, actualChunk2.getBChunk().getBData());

        Chunk actualChunk3 = actualChunks.get(2);
        assertNotNull(actualChunk3);
        assertEquals("Chunk 3", actualChunk3.getChunkInfo().getName());
        assertEquals(ChunkType.C, actualChunk3.getChunkInfo().getChunkType());
        assertEquals(CTypeData.B, actualChunk3.getCChunk().getCData());
    }

    @Test
    public void testDynamicTypeChunkList() throws IOException {
        TestDynamicTypeChunkList actual = null;
        TestDynamicTypeChunkList input = new TestDynamicTypeChunkList();

        input.setChunks(List.of(
                new DynamicTypeChunk(new ChunkInfo("Chunk 1", ChunkType.A), new AChunk("A data")),
                new DynamicTypeChunk(new ChunkInfo("Chunk 2", ChunkType.B), new BChunk(123)),
                new DynamicTypeChunk(new ChunkInfo("Chunk 3", ChunkType.C), new CChunk(CTypeData.B))
        ));

        Binss<TestDynamicTypeChunkList> binss = new Binss<>(TestDynamicTypeChunkList.class);

        byte[] output;

        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            binss.serialize(os, input);
            output = os.toByteArray();
        }

        assertNotNull(output);
        assertThat(output.length, greaterThan(0));

        try (ByteArrayInputStream is = new ByteArrayInputStream(output)) {
            actual = binss.deserialize(is);
        }

        assertNotNull(actual);

        assertEquals(3, actual.getChunksCount());

        List<DynamicTypeChunk> actualChunks = actual.getChunks();
        assertNotNull(actualChunks);
        assertEquals(3, actualChunks.size());

        DynamicTypeChunk actualChunk1 = actualChunks.get(0);
        assertNotNull(actualChunk1);
        assertEquals("Chunk 1", actualChunk1.getChunkInfo().getName());
        assertEquals(ChunkType.A, actualChunk1.getChunkInfo().getChunkType());
        assertThat(actualChunk1.getChunk(), instanceOf(AChunk.class));
        assertEquals("A data", ((AChunk) actualChunk1.getChunk()).getAData());

        DynamicTypeChunk actualChunk2 = actualChunks.get(1);
        assertNotNull(actualChunk2);
        assertEquals("Chunk 2", actualChunk2.getChunkInfo().getName());
        assertEquals(ChunkType.B, actualChunk2.getChunkInfo().getChunkType());
        assertThat(actualChunk2.getChunk(), instanceOf(BChunk.class));
        assertEquals(123, ((BChunk) actualChunk2.getChunk()).getBData());

        DynamicTypeChunk actualChunk3 = actualChunks.get(2);
        assertNotNull(actualChunk3);
        assertEquals("Chunk 3", actualChunk3.getChunkInfo().getName());
        assertEquals(ChunkType.C, actualChunk3.getChunkInfo().getChunkType());
        assertThat(actualChunk3.getChunk(), instanceOf(CChunk.class));
        assertEquals(CTypeData.B, ((CChunk) actualChunk3.getChunk()).getCData());
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TestList {
        @Order(0)
        @RefPlaceholder("chunksCount")
        @NumberType(value = Type.SIGNED_INT)
        private Integer chunksCount;

        @Order(1)
        @SequenceLength(ref = "chunksCount")
        private List<Chunk> chunks;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Chunk {
        @Order(0)
        @RefPlaceholder(value = "chunkInfo", type = RefPlaceholder.Type.VALUE)
        private ChunkInfo chunkInfo;

        @Order(1)
        @Condition("chunkInfo.chunkType == 'A'")
        private AChunk aChunk;

        @Order(2)
        @Condition("chunkInfo.chunkType == 'B'")
        private BChunk bChunk;

        @Order(3)
        @Condition("chunkInfo.chunkType == 'C'")
        private CChunk cChunk;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TestDynamicTypeChunkList {
        @Order(0)
        @RefPlaceholder("chunksCount")
        @NumberType(value = Type.SIGNED_INT)
        private Integer chunksCount;

        @Order(1)
        @SequenceLength(ref = "chunksCount")
        private List<DynamicTypeChunk> chunks;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DynamicTypeChunk {
        @Order(0)
        @RefPlaceholder(value = "chunkInfo", type = RefPlaceholder.Type.VALUE)
        private ChunkInfo chunkInfo;

        @Order(1)
        @DynamicType({
                @DynamicType.Selector(condition = @Condition("chunkInfo.chunkType == 'A'"), type = AChunk.class),
                @DynamicType.Selector(condition = @Condition("chunkInfo.chunkType == 'B'"), type = BChunk.class),
                @DynamicType.Selector(condition = @Condition("chunkInfo.chunkType == 'C'"), type = CChunk.class)}
        )
        private Object chunk;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ChunkInfo {
        @Order(0)
        @NullTerminatedStringType(10)
        private String name;

        @Order(1)
        @EnumType(valueRetrieval = EnumType.ValueRetrieval.NAME, value = Type.STRING, length = 5)
        private ChunkType chunkType;
    }

    public static enum ChunkType {
        A, B, C
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AChunk {
        @Order(0)
        @NullTerminatedStringType(10)
        private String aData;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class BChunk {
        @Order(0)
        @NumberType(value = Type.SIGNED_INT)
        private Integer bData;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CChunk {
        @Order(0)
        @EnumType(valueRetrieval = EnumType.ValueRetrieval.NAME, value = Type.STRING, length = 5)
        private CTypeData cData;
    }

    public static enum CTypeData {
        A, B, C
    }
}
