package com.detornium.binss;

import com.detornium.binss.providers.ValuesProvider;

import java.util.Optional;

public class DeserializationContext {
    private final ValuesProvider valuesProvider;

    public DeserializationContext(ValuesProvider valuesProvider) {
        this.valuesProvider = valuesProvider;
    }

    public void provideReferenceValue(String refName, Object value) {
        valuesProvider.provideValue(refName, value);
    }

    public <T> Optional<T> getReferenceValue(String refName, Class<T> valueClass) {
        return valuesProvider.getValue(refName, valueClass);
    }

    public Object getReferenceValue(String refName) {
        return valuesProvider.getValue(refName);
    }
}
