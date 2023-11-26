package com.detornium.binss;

import com.detornium.binss.annotations.*;
import com.detornium.binss.io.BinaryInputStream;
import com.detornium.binss.io.BinaryOutputStream;
import lombok.Data;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.greaterThan;
import static org.junit.jupiter.api.Assertions.*;

public class BinssTest {

    @Data
    public static class TestBean {
        @Order(0)
        @NullTerminatedStringType(20)
        private String testString;

        @Order(1)
        @NumberType(Type.UNSIGNED_BYTE)
        private Integer testUByte;

        @Order(2)
        @NumberType(Type.UNSIGNED_SHORT)
        private Integer testUShort;

        @Order(3)
        @NumberType(Type.UNSIGNED_INT)
        private Long testUInt;

        @Order(4)
        @NumberType(Type.SIGNED_BYTE)
        private Byte testByte;

        @Order(5)
        @NumberType(Type.SIGNED_SHORT)
        private Short testShort;

        @Order(6)
        @NumberType(Type.SIGNED_INT)
        private Integer testInt;

        @Order(7)
        @NumberType(Type.SIGNED_LONG)
        private Long testLong;

        @Order(8)
        @NumberType(Type.FLOAT)
        private Float testFloat;

        @Order(9)
        @NumberType(Type.DOUBLE)
        private Double testDouble;

        @Order(10)
        @NumberType(Type.UNSIGNED_SHORT)
        private Long testToBiggerConversion;

        @Order(11)
        @NumberType(Type.UNSIGNED_INT)
        private Integer testToSmallerConversion;

        @Order(12)
        @NumberType(value = Type.STRING, length = 15)
        private Integer testIntegerToStringConversion;

        @Order(13)
        @NumberType(Type.UNSIGNED_BYTE)
        private String testStringToByteConversion;

        @Order(14)
        @EnumType(value = Type.UNSIGNED_BYTE, valueRetrieval = EnumType.ValueRetrieval.ORDINAL)
        private TestEnum testEnum;

        @Order(15)
        @EnumType(value = Type.STRING, length = 10, valueRetrieval = EnumType.ValueRetrieval.NAME)
        private TestEnum testEnumString;

        @Order(16)
        @EnumType(value = Type.UNSIGNED_BYTE, valueRetrieval = EnumType.ValueRetrieval.LOOKUP, valueRetrievalMethod = "getValue")
        private TestEnum testEnumValueRetrievalLookup;
    }

    @Test
    public void testBean() throws IOException {
        TestBean in = new TestBean();
        in.setTestString("Hello World");
        in.setTestUByte(240);
        in.setTestUShort(40000);
        in.setTestUInt(2147483648L);
        in.setTestByte((byte) -128);
        in.setTestShort((short) -32768);
        in.setTestInt(-2147483648);
        in.setTestLong(-9223372036854775808L);
        in.setTestFloat(1.23456789f);
        in.setTestDouble(1.23456789);
        in.setTestToBiggerConversion(Short.valueOf(Short.MAX_VALUE).longValue());
        in.setTestToSmallerConversion(Integer.MAX_VALUE);
        in.setTestIntegerToStringConversion(123456789);
        in.setTestStringToByteConversion("123");
        in.setTestEnum(TestEnum.B);
        in.setTestEnumString(TestEnum.C);
        in.setTestEnumValueRetrievalLookup(TestEnum.B);

        Binss<TestBean> binss = new Binss<>(TestBean.class);
        TestBean out = writeRead(binss, binss, in);

        assertEquals(in.getTestString(), out.getTestString());
        assertEquals(in.getTestUByte(), out.getTestUByte());
        assertEquals(in.getTestUShort(), out.getTestUShort());
        assertEquals(in.getTestUInt(), out.getTestUInt());
        assertEquals(in.getTestByte(), out.getTestByte());
        assertEquals(in.getTestShort(), out.getTestShort());
        assertEquals(in.getTestInt(), out.getTestInt());
        assertEquals(in.getTestLong(), out.getTestLong());
        assertEquals(in.getTestFloat(), out.getTestFloat());
        assertEquals(in.getTestDouble(), out.getTestDouble());
        assertEquals(in.getTestToBiggerConversion(), out.getTestToBiggerConversion());
        assertEquals(in.getTestToSmallerConversion(), out.getTestToSmallerConversion());
        assertEquals(in.getTestIntegerToStringConversion(), out.getTestIntegerToStringConversion());
        assertEquals(in.getTestStringToByteConversion(), out.getTestStringToByteConversion());
        assertEquals(in.getTestEnum(), out.getTestEnum());
        assertEquals(in.getTestEnumString(), out.getTestEnumString());
        assertEquals(in.getTestEnumValueRetrievalLookup(), out.getTestEnumValueRetrievalLookup());
    }

    @Data
    public static class TestFixedLengthSequences {
        @Order(0)
        @SequenceLength(10)
        @NumberType(Type.UNSIGNED_BYTE)
        private Integer[] testArray;

        @Order(1)
        @SequenceLength(10)
        @NumberType(Type.UNSIGNED_BYTE)
        private List<Integer> testList;

        @Order(2)
        @SequenceLength(10)
        @NumberType(Type.UNSIGNED_BYTE)
        private Set<Integer> testSet;
    }

    @Test
    public void testFixedLengthSequences() throws IOException {
        TestFixedLengthSequences in = new TestFixedLengthSequences();
        in.setTestArray(new Integer[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10});
        in.setTestList(Arrays.asList(11, 12, 13, 14, 15, 16, 17, 18, 19, 20));
        in.setTestSet(new LinkedHashSet<>(Arrays.asList(21, 22, 23, 24, 24, 26, 27, 28, 29, 30, 31)));

        Binss<TestFixedLengthSequences> binss = new Binss<>(TestFixedLengthSequences.class);
        TestFixedLengthSequences out = writeRead(binss, binss, in);

        assertArrayEquals(in.getTestArray(), out.getTestArray());
        assertEquals(in.getTestList(), out.getTestList());
        assertEquals(in.getTestSet(), out.getTestSet());
    }

    @Data
    public static class TestSequenceWithLengthReference {
        @Order(0)
        @RefPlaceholder("listSize")
        @NumberType(Type.UNSIGNED_SHORT)
        private Integer listSize;

        @Order(1)
        @NullTerminatedStringType(10)
        private String testString;

        @Order(2)
        @SequenceLength(ref = "listSize")
        @NumberType(Type.UNSIGNED_BYTE)
        private List<Integer> testList;
    }

    @Test
    public void testSequenceWithLengthReference() throws IOException {
        TestSequenceWithLengthReference in = new TestSequenceWithLengthReference();
        in.setTestString("ttt");
        in.setTestList(Arrays.asList(1, 2, 3, 4, 5, 6));

        Binss<TestSequenceWithLengthReference> binss = new Binss<>(TestSequenceWithLengthReference.class);
        TestSequenceWithLengthReference out = writeRead(binss, binss, in);

        assertEquals(in.getTestList().size(), out.getListSize());
        assertEquals(in.getTestString(), out.getTestString());
        assertEquals(in.getTestList(), out.getTestList());
    }

    @Data
    private static class TestBasicOffsetWrite {
        @Order(0)
        @NullTerminatedStringType(3)
        private String identifier;

        @Order(1)
        @RefPlaceholder("textOffset")
        @NumberType(Type.UNSIGNED_SHORT)
        private Integer textOffset;

        @Order(2)
        @NullTerminatedStringType(20)
        private String data;

        @Order(3)
        @Offset(ref = "textOffset")
        @NullTerminatedStringType(20)
        private String text;
    }

    @Data
    public static class TestBasicOffsetRead {
        @Order(0)
        @NullTerminatedStringType(3)
        private String identifier;

        @Order(1)
        @RefPlaceholder("textOffset")
        @NumberType(Type.UNSIGNED_SHORT)
        private Integer textOffset;

        @Order(2)
        @Offset(ref = "textOffset")
        @NullTerminatedStringType(20)
        private String text;
    }

    @Test
    public void testBasicOffset() throws IOException {
        TestBasicOffsetWrite in = new TestBasicOffsetWrite();
        in.setIdentifier("ab");
        in.setData("some data");
        in.setText("some text");

        Binss<TestBasicOffsetWrite> binssWrite = new Binss<>(TestBasicOffsetWrite.class);
        Binss<TestBasicOffsetRead> binssRead = new Binss<>(TestBasicOffsetRead.class);
        TestBasicOffsetRead out = writeRead(binssWrite, binssRead, in);

        assertEquals(in.getIdentifier(), out.getIdentifier());
        assertEquals(in.getText(), out.getText());
    }

    @RequiredArgsConstructor
    @Getter
    public static enum TestEnum {
        A(1),
        B(2),
        C(3);

        private final int value;
    }

    public static class CustomEnumSerializer<T extends Enum> extends Serializer<T> {
        public CustomEnumSerializer(BinssContext context, Class<T> clazz, Annotations annotations) {
            super(clazz);
        }

        @Override
        public T read(DeserializationContext context, BinaryInputStream is) throws IOException {
            return getObjectClass().getEnumConstants()[is.readByte()];
        }

        @Override
        public void write(SerializationContext context, BinaryOutputStream os, T object) throws IOException {
            os.writeByte((byte) object.ordinal());
        }
    }

    @Data
    public static class TestFieldCustomSerializer {
        @Order(0)
        @SerializedBy(CustomEnumSerializer.class)
        private TestEnum testEnum;
    }

    @Test
    public void testCustomFieldSerializer() throws IOException {
        TestFieldCustomSerializer in = new TestFieldCustomSerializer();
        in.setTestEnum(TestEnum.B);

        Binss<TestFieldCustomSerializer> binss = new Binss<>(TestFieldCustomSerializer.class);
        TestFieldCustomSerializer out = writeRead(binss, binss, in);

        assertEquals(in.getTestEnum(), out.getTestEnum());
    }

    @SerializedBy(CustomEnumSerializer.class)
    public static enum TestCustomClassSerializer {
        A, B, C
    }

    @Test
    public void testCustomClassSerializer() throws IOException {
        TestCustomClassSerializer in = TestCustomClassSerializer.B;

        Binss<TestCustomClassSerializer> binss = new Binss<>(TestCustomClassSerializer.class);
        TestCustomClassSerializer out = writeRead(binss, binss, in);

        assertEquals(in, out);
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    @SerializedBy(CustomEnumSerializer.class)
    public @interface CustomSerializerAnnotation {
    }

    @SerializedBy(CustomEnumSerializer.class)
    public static enum TestCustomSerializerAnnotation {
        A, B, C
    }

    @Test
    public void testCustomSerializerAnnotation() throws IOException {
        TestCustomSerializerAnnotation in = TestCustomSerializerAnnotation.B;

        Binss<TestCustomSerializerAnnotation> binss = new Binss<>(TestCustomSerializerAnnotation.class);
        TestCustomSerializerAnnotation out = writeRead(binss, binss, in);

        assertEquals(in, out);
    }

    @Data
    public static class TestFieldCondition {
        @Order(0)
        @NumberType(Type.UNSIGNED_BYTE)
        @RefPlaceholder(value = "version", type = RefPlaceholder.Type.VALUE)
        private Integer version;

        @Order(1)
        @Condition("version >= 1")
        @NullTerminatedStringType(10)
        private String name;

        @Order(2)
        @Condition("version > 1")
        @NullTerminatedStringType(20)
        private String description;
    }

    @Test
    public void testFieldCondition() throws IOException {
        TestFieldCondition in = new TestFieldCondition();
        in.setVersion(1);
        in.setName("name");
        in.setDescription("description");

        Binss<TestFieldCondition> binss = new Binss<>(TestFieldCondition.class);
        TestFieldCondition out = writeRead(binss, binss, in);

        assertEquals(in.getVersion(), out.getVersion());
        assertEquals(in.getName(), out.getName());
        assertNull(out.getDescription());

        in.setVersion(2);
        out = writeRead(binss, binss, in);

        assertEquals(in.getVersion(), out.getVersion());
        assertEquals(in.getName(), out.getName());
        assertEquals(in.getDescription(), out.getDescription());
    }

    @Data
    public static class TestNonBooleanFieldCondition {
        @Order(0)
        @NumberType(Type.UNSIGNED_BYTE)
        @RefPlaceholder(value = "version", type = RefPlaceholder.Type.VALUE)
        private Integer version;

        @Order(1)
        @Condition("version + 1")
        @NullTerminatedStringType(10)
        private String name;
    }

    @Test
    public void testNonBooleanFieldCondition() {
        TestNonBooleanFieldCondition in = new TestNonBooleanFieldCondition();
        in.setVersion(1);
        in.setName("name");

        Binss<TestNonBooleanFieldCondition> binss = new Binss<>(TestNonBooleanFieldCondition.class);
        assertThrows(SerializationException.class, () -> {
            try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
                binss.serialize(os, in);
            }
        });
    }

    private <T, R> R writeRead(Binss<T> binssWrite, Binss<R> binssRead, T in) throws IOException {
        byte[] output;

        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            binssWrite.serialize(os, in);
            output = os.toByteArray();
        }

        assertNotNull(output);
        assertThat(output.length, greaterThan(0));

        try (ByteArrayInputStream is = new ByteArrayInputStream(output)) {
            return binssRead.deserialize(is);
        }
    }

}
