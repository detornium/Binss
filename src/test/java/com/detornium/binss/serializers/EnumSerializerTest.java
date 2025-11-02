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

import com.detornium.binss.AnnotatedClass;
import com.detornium.binss.BinssContext;
import com.detornium.binss.SerializationException;
import com.detornium.binss.Serializer;
import com.detornium.binss.annotations.EnumType;
import com.detornium.binss.annotations.Type;
import com.detornium.binss.io.BinaryInputStream;
import com.detornium.binss.io.BinaryOutputStream;
import com.detornium.binss.providers.ValueConverterProvider;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.greaterThan;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Named.named;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EnumSerializerTest {

    @Mock
    private BinssContext context;

    private static ValueConverterProvider valueConverterProvider;

    @BeforeAll
    public static void setUp() {
        valueConverterProvider = new ValueConverterProvider();
    }

    @BeforeEach
    public void setUpTest() {
        reset(context);
        lenient().when(context.getValueConverterProvider()).thenReturn(valueConverterProvider);
    }

    public static Stream<Arguments> validInputs() {
        return Stream.of(
                arguments(
                        named("Name", mockEnumType(Type.STRING, 10, EnumType.ValueRetrieval.NAME, null, null)),
                        TestAnimalSpecies.class, TestAnimalSpecies.CAT),

                arguments(
                        named("Ordinal", mockEnumType(Type.SIGNED_INT, 0, EnumType.ValueRetrieval.ORDINAL, "", "")),
                        TestAnimalSpecies.class, TestAnimalSpecies.CAT),

                arguments(
                        named("Value retrieval using method name", mockEnumType(Type.SIGNED_INT, 0, EnumType.ValueRetrieval.LOOKUP, "getValue", "")),
                        TestAnimalSpecies.class, TestAnimalSpecies.CAT),

                arguments(
                        named("Value retrieval and lookup using method names", mockEnumType(Type.SIGNED_INT, 0, EnumType.ValueRetrieval.LOOKUP, "getValue", "lookup")),
                        TestAnimalSpecies.class, TestAnimalSpecies.CAT),

                arguments(
                        named("Value retrieval using annotated method", mockEnumType(Type.SIGNED_INT, 0, EnumType.ValueRetrieval.LOOKUP, "", "")),
                        TestAnimalSpeciesAnnotatedValue.class, TestAnimalSpeciesAnnotatedValue.CAT),

                arguments(
                        named("Value retrieval and lookup using annotated methods", mockEnumType(Type.SIGNED_INT, 0, EnumType.ValueRetrieval.LOOKUP, "", "")),
                        TestAnimalSpeciesFullyAnnotated.class, TestAnimalSpeciesFullyAnnotated.CAT)
        );
    }

    public static Stream<Arguments> invalidInputs() {
        return Stream.of(
                arguments(
                        named("No value converter available", mockEnumType(Type.STRING, 0, EnumType.ValueRetrieval.LOOKUP, "getCharValue", "")),
                        TestAnimalSpecies.class, TestAnimalSpecies.CAT),

                arguments(
                        named("No value retrieval method", mockEnumType(Type.SIGNED_INT, 0, EnumType.ValueRetrieval.LOOKUP, "", "")),
                        TestAnimalSpecies.class, TestAnimalSpecies.CAT),

                arguments(
                        named("Incorrect value retrieval method", mockEnumType(Type.SIGNED_INT, 0, EnumType.ValueRetrieval.LOOKUP, "get", "")),
                        TestAnimalSpecies.class, TestAnimalSpecies.CAT),

                arguments(
                        named("Incorrect lookup method", mockEnumType(Type.SIGNED_INT, 0, EnumType.ValueRetrieval.LOOKUP, "getValue", "lk")),
                        TestAnimalSpecies.class, TestAnimalSpecies.CAT),

                arguments(
                        named("Different types for retrieval/lookup", mockEnumType(Type.STRING, 10, EnumType.ValueRetrieval.LOOKUP, "getStringValue", "lookup")),
                        TestAnimalSpecies.class, TestAnimalSpecies.CAT)

        );
    }

    @DisplayName("Test valid inputs")
    @ParameterizedTest(name = "[{index}] => {0}")
    @MethodSource("validInputs")
    public <T extends Enum<T>> void test(EnumType enumType, Class<T> clazz, T in) throws IOException {
        EnumSerializer<T> enumSerializer = new EnumSerializer<>(context, new AnnotatedClass<>(clazz, List.of(enumType)));

        T actual = writeRead(enumSerializer, in);

        assertNotNull(actual);
        assertEquals(in, actual);
    }

    @DisplayName("Test invalid inputs")
    @ParameterizedTest(name = "[{index}] => {0}")
    @MethodSource("invalidInputs")
    public <T extends Enum<T>> void testExceptions(EnumType enumType, Class<T> clazz, T in) {
        assertThrows(SerializationException.class, () ->
                writeRead(new EnumSerializer<>(context, new AnnotatedClass<>(clazz, List.of(enumType))), in)
        );
    }

    @RequiredArgsConstructor
    @Getter
    public enum TestAnimalSpecies {
        DOG(0, 'd', "Dog"), CAT(2, 'c', "Cat"), FISH(5, 'f', "Fish");

        private final int value;
        private final char charValue;
        private final String stringValue;

        private static final java.util.Map<Integer, TestAnimalSpecies> lookupMap =
                Stream.of(TestAnimalSpecies.values()).collect(Collectors.toMap(TestAnimalSpecies::getValue, e -> e));

        public static TestAnimalSpecies lookup(int value) {
            return lookupMap.get(value);
        }
    }

    @RequiredArgsConstructor
    public enum TestAnimalSpeciesAnnotatedValue {
        DOG(0), CAT(2), FISH(5);

        private final int value;

        @EnumType.Value
        public int getValue() {
            return value;
        }
    }

    @RequiredArgsConstructor
    public enum TestAnimalSpeciesFullyAnnotated {
        DOG(0), CAT(2), FISH(5);

        private final int value;

        @EnumType.Value
        public int getValue() {
            return value;
        }

        private static final java.util.Map<Integer, TestAnimalSpeciesFullyAnnotated> lookupMap =
                Stream.of(TestAnimalSpeciesFullyAnnotated.values()).collect(Collectors.toMap(TestAnimalSpeciesFullyAnnotated::getValue, e -> e));

        @EnumType.Lookup
        public static TestAnimalSpeciesFullyAnnotated lookup(int value) {
            return lookupMap.get(value);
        }
    }

    private static EnumType mockEnumType(Type type, int length, EnumType.ValueRetrieval valueRetrieval, String valueRetrievalMethod, String lookupMethod) {
        EnumType enumType = Mockito.mock(EnumType.class);
        when(enumType.value()).thenReturn(type);
        lenient().when(enumType.length()).thenReturn(length);
        when(enumType.valueRetrieval()).thenReturn(valueRetrieval);
        lenient().when(enumType.valueRetrievalMethod()).thenReturn(valueRetrievalMethod);
        lenient().when(enumType.lookupMethod()).thenReturn(lookupMethod);
        doReturn(EnumType.class).when(enumType).annotationType();
        return enumType;
    }

    private <T> T writeRead(Serializer<T> serializer, T in) throws IOException {
        byte[] output;

        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            serializer.write(null, new BinaryOutputStream(os), in);
            output = os.toByteArray();
        }

        assertNotNull(output);
        assertThat(output.length, greaterThan(0));

        try (ByteArrayInputStream is = new ByteArrayInputStream(output)) {
            return serializer.read(null, new BinaryInputStream(is));
        }
    }
}
