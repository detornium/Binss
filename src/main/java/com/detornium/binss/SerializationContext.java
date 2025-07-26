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

package com.detornium.binss;

import com.detornium.binss.providers.ValueProvisionListener;
import com.detornium.binss.providers.ValuesProvider;

import java.util.Optional;

public class SerializationContext {
    private final ValuesProvider valuesProvider;

    public SerializationContext(ValuesProvider valuesProvider) {
        this.valuesProvider = valuesProvider;
    }

    public void provideReferenceValue(String refName, Object value) {
        valuesProvider.provideValue(refName, value);
    }

    public <T> void addValueProvisionListener(String refName, Class<T> valueClass, ValueProvisionListener<T> listener) {
        valuesProvider.addValueProvisionListener(refName, valueClass, listener);
    }

    public Object getReferenceValue(String refName) {
        return valuesProvider.getValue(refName);
    }

    public <T> Optional<T> getReferenceValue(String refName, Class<T> valueClass) {
        return valuesProvider.getValue(refName, valueClass);
    }

}