package com.detornium.binss.serializers;

import com.detornium.binss.AbstractTest;
import com.detornium.binss.Binss;
import com.detornium.binss.annotations.*;
import lombok.Data;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.*;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class MapSerializerTest extends AbstractTest {

    @Test
    public void testSimpleMap() throws IOException {
        TestSimpleMap input = new TestSimpleMap();
        input.setMap(Map.of("key1", 123, "key2", 456));

        Binss<TestSimpleMap> binss = new Binss<>(TestSimpleMap.class);
        TestSimpleMap actual = writeRead(binss, binss, input);

        assertNotNull(actual);
        assertEquals(2, actual.getSize());
        assertNotNull(actual.getMap());
        assertThat(actual.getMap(), instanceOf(LinkedHashMap.class));
        assertEquals(2, actual.getMap().size());
        assertEquals(123, actual.getMap().get("key1"));
        assertEquals(456, actual.getMap().get("key2"));
    }

    @Test
    public void testSortedMap() throws IOException {
        TestSortedMap input = new TestSortedMap();
        input.setMap(new TreeMap<>(Map.of("key2", 456, "key3", 789,"key1", 123)));

        Binss<TestSortedMap> binss = new Binss<>(TestSortedMap.class);
        TestSortedMap actual = writeRead(binss, binss, input);

        assertNotNull(actual);
        assertEquals(3, actual.getSize());
        assertNotNull(actual.getMap());
        assertThat(actual.getMap(), instanceOf(TreeMap.class));
        assertEquals(3, actual.getMap().size());
        assertEquals(123, actual.getMap().get("key1"));
        assertEquals(456, actual.getMap().get("key2"));
        assertEquals(789, actual.getMap().get("key3"));
    }

    @Test
    public void testSpecificMap() throws IOException {
        TestSpecificMap input = new TestSpecificMap();
        input.setMap(new HashMap<>(Map.of("key2", 456, "key3", 789,"key1", 123)));

        Binss<TestSpecificMap> binss = new Binss<>(TestSpecificMap.class);
        TestSpecificMap actual = writeRead(binss, binss, input);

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
    public static final class TestSimpleMap {
        @Order(0)
        @RefPlaceholder("size")
        @NumberType(Type.SIGNED_INT)
        private Integer size;

        @Order(1)
        @SequenceLength(ref = "size")
        private Map<@NullTerminatedStringType(20) String, @NumberType(Type.SIGNED_INT) Integer> map;
    }

    @Data
    public static final class TestSortedMap {
        @Order(0)
        @RefPlaceholder("size")
        @NumberType(Type.SIGNED_INT)
        private Integer size;

        @Order(1)
        @SequenceLength(ref = "size")
        private SortedMap<@NullTerminatedStringType(20) String, @NumberType(Type.SIGNED_INT) Integer> map;
    }

    @Data
    public static final class TestSpecificMap {
        @Order(0)
        @RefPlaceholder("size")
        @NumberType(Type.SIGNED_INT)
        private Integer size;

        @Order(1)
        @SequenceLength(ref = "size")
        private HashMap<@NullTerminatedStringType(20) String, @NumberType(Type.SIGNED_INT) Integer> map;
    }

}
