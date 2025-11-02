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

import com.detornium.binss.SerializationException;
import org.apache.commons.beanutils.PropertyUtils;

import java.lang.reflect.InvocationTargetException;
import java.util.*;

public class ValuesProvider {
    public static final String PROPERTIES_SEPARATOR = ".";
    public static final String PROPERTIES_SEPARATOR_REGEX = "\\.";

    private final ValueConverterProvider valueConverterProvider;

    private final Map<String, Object> providedValues = new HashMap<>();
    private final Map<String, List<ProvisionListenerData<Object>>> provisionListeners = new HashMap<>();

    public ValuesProvider(ValueConverterProvider valueConverterProvider) {
        this.valueConverterProvider = valueConverterProvider;
    }

    public void provideValue(String key, Object value) {
        if (key.contains(PROPERTIES_SEPARATOR)) {
            throw new SerializationException("Nested value keys are not supported");
        }

        providedValues.put(key, value);

        provisionListeners.getOrDefault(key, Collections.emptyList()).forEach(listenerData -> {
            try {
                var valueToProvide = listenerData.property() == null ? value : PropertyUtils.getNestedProperty(value, listenerData.property());
                listenerData.listener().accept(valueConverterProvider.convertValue(valueToProvide, listenerData.valueClass()));
            } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
                throw new SerializationException(e);
            }
        });

        provisionListeners.remove(key);
    }

    @SuppressWarnings("unchecked")
    public <T> void addValueProvisionListener(String name, Class<T> valueClass, ValueProvisionListener<T> listener) {
        KeyProperty keyProperty = new KeyProperty(name);

        var data = (ProvisionListenerData<Object>) new ProvisionListenerData<>(keyProperty.getProperty(), valueClass, listener);
        provisionListeners.computeIfAbsent(keyProperty.getKey(), k -> new ArrayList<>()).add(data);
    }

    public <T> Optional<T> getValue(String name, Class<T> valueClass) {
        return Optional.ofNullable(getValue(name)).map(value -> valueConverterProvider.convertValue(value, valueClass));
    }

    public Object getValue(String name) {
        try {
            KeyProperty keyProperty = new KeyProperty(name);

            return keyProperty.getProperty() == null
                    ? providedValues.get(keyProperty.getKey())
                    : PropertyUtils.getNestedProperty(providedValues.get(keyProperty.getKey()), keyProperty.getProperty());

        } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            throw new SerializationException(e);
        }
    }

    private static class KeyProperty {
        private final String key;
        private final String property;

        public KeyProperty(String key) {
            if (key.contains(PROPERTIES_SEPARATOR)) {
                String[] parts = key.split(PROPERTIES_SEPARATOR_REGEX, 2);
                this.key = parts[0];
                this.property = parts[1];
            } else {
                this.key = key;
                this.property = null;
            }
        }

        public String getKey() {
            return key;
        }

        public String getProperty() {
            return property;
        }
    }

    private record ProvisionListenerData<T>(String property, Class<T> valueClass, ValueProvisionListener<T> listener) {
    }
}
