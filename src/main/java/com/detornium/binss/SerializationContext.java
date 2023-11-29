package com.detornium.binss;

import com.detornium.binss.providers.ValueProvisionListener;
import com.detornium.binss.providers.ValuesProvider;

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

}