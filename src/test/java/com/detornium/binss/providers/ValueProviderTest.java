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

package com.detornium.binss.providers;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)

public class ValueProviderTest {

    @Mock
    private ValueConverterProvider valueConverterProvider;

    private ValuesProvider valueProvider;

    @BeforeEach
    public void setUp() {
        lenient().when(valueConverterProvider.convertValue(anyString(), eq(Integer.class)))
                .thenAnswer(invocation -> Integer.valueOf((String) invocation.getArgument(0)));

        valueProvider = new ValuesProvider(valueConverterProvider);
    }

    @Test
    public void testGetValue() {
        valueProvider.provideValue("a", "value");
        Object value = valueProvider.getValue("a");
        assert value.equals("value");
    }

    @Test
    public void getValueWithConversion() {
        valueProvider.provideValue("a", "1");
        Optional<Integer> res = valueProvider.getValue("a", Integer.class);

        assertTrue(res.isPresent());
        assertEquals(1, res.get());
    }

    @Test
    public void testAddValueProvisionListener() {
        ValueProvisionListener<Integer> valueProvisionListenerSpy = spy(ValueProvisionListener.class);

        valueProvider.addValueProvisionListener("a", Integer.class, valueProvisionListenerSpy);
        valueProvider.provideValue("a", "1");

        verify(valueProvisionListenerSpy).accept(1);
    }

    @Test
    public void testGetValueNested() {
        valueProvider.provideValue("a", new A(new B("1")));
        Object value = valueProvider.getValue("a.property.value");
        assert value.equals("1");
    }

    @Test
    public void testAddValueProvisionListenerNested() {
        ValueProvisionListener<Integer> valueProvisionListenerSpy = spy(ValueProvisionListener.class);

        valueProvider.addValueProvisionListener("a.property.value", Integer.class, valueProvisionListenerSpy);
        valueProvider.provideValue("a", new A(new B("1")));

        verify(valueProvisionListenerSpy).accept(1);
    }

    @Data
    @RequiredArgsConstructor
    public static class B {
        private final String value;
    }

    @Data
    @RequiredArgsConstructor
    public static class A {
        private final B property;
    }
}
