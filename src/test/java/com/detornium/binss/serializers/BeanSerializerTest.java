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
import com.detornium.binss.io.BinaryInputStream;
import lombok.Data;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.greaterThan;
import static org.junit.jupiter.api.Assertions.*;

public class BeanSerializerTest extends AbstractTest {

    @RequiredArgsConstructor
    @Getter
    public enum TestEnum {
        A(1),
        B(2),
        C(3);

        private final int value;
    }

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
    public static class TestBeanSubclassA {
        @Order(1)
        @NullTerminatedStringType(20)
        private String testString1;
    }

    @Data
    @Inheritance(InheritanceType.AFTER)
    public static class TestBeanSubclassB extends TestBeanSubclassA {
        @Order(0)
        @NullTerminatedStringType(20)
        private String testString2;
    }

    @Test
    public void testMergeAfter() throws IOException {
        TestBeanSubclassB in = new TestBeanSubclassB();
        in.setTestString1("Hello World");
        in.setTestString2("Hello World 2");

        try (BinaryInputStream is = new BinaryInputStream(write(in))) {
            String string1 = is.readNullTerminatedString(20);
            String string2 = is.readNullTerminatedString(20);

            assertEquals(in.getTestString1(), string1);
            assertEquals(in.getTestString2(), string2);
        }
    }

    @Data
    @Inheritance(InheritanceType.BEFORE)
    public static class TestBeanSubclassC extends TestBeanSubclassA {
        @Order(2)
        @NullTerminatedStringType(20)
        private String testString2;
    }

    @Test
    public void testMergeBefore() throws IOException {
        TestBeanSubclassC in = new TestBeanSubclassC();
        in.setTestString1("Hello World");
        in.setTestString2("Hello World 2");

        try (BinaryInputStream is = new BinaryInputStream(write(in))) {
            String string2 = is.readNullTerminatedString(20);
            String string1 = is.readNullTerminatedString(20);

            assertEquals(in.getTestString1(), string1);
            assertEquals(in.getTestString2(), string2);
        }
    }

    @Data
    public static class TestMergeOrderDataA {
        @Order(0)
        @NullTerminatedStringType(20)
        private String testString1;

        @Order(2)
        @NullTerminatedStringType(20)
        private String testString3;
    }

    @Data
    @Inheritance(InheritanceType.MERGE)
    public static class TestMergeOrderDataB extends TestMergeOrderDataA {
        @Order(1)
        @NullTerminatedStringType(20)
        private String testString2;
    }

    @Test
    public void testMergeOrder() throws IOException {
        TestMergeOrderDataB in = new TestMergeOrderDataB();
        in.setTestString1("Hello World");
        in.setTestString2("Hello World 2");
        in.setTestString3("Hello World 3");

        try (BinaryInputStream is = new BinaryInputStream(write(in))) {
            String string1 = is.readNullTerminatedString(20);
            String string2 = is.readNullTerminatedString(20);
            String string3 = is.readNullTerminatedString(20);

            assertEquals(in.getTestString1(), string1);
            assertEquals(in.getTestString2(), string2);
            assertEquals(in.getTestString3(), string3);
        }
    }

    @Data
    @Inheritance(InheritanceType.MERGE)
    public static class TestIncorrectMerge extends TestBeanSubclassC {
        @Order(2)
        @NullTerminatedStringType(20)
        private String testString3;
    }

    @Test
    public void testIncorrectMerge() {
        TestIncorrectMerge in = new TestIncorrectMerge();
        in.setTestString1("Hello World");
        in.setTestString2("Hello World 2");
        in.setTestString3("Hello World 3");

        assertThrows(SerializationException.class, () -> {
            write(in);
        });
    }

    @SuppressWarnings("unchecked")
    private <T> InputStream write(T in) throws IOException {
        byte[] output;

        Binss<T> binssWrite = new Binss<>((Class<T>) in.getClass());

        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            binssWrite.serialize(os, in);
            output = os.toByteArray();
        }

        assertNotNull(output);
        assertThat(output.length, greaterThan(0));

        return new ByteArrayInputStream(output);
    }
}
