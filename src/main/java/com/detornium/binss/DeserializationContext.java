package com.detornium.binss;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class DeserializationContext {
    private BinssContext binssContext;
    private Map<String, Object> providedValues = new HashMap<>();

    public DeserializationContext(BinssContext binssContext) {
        this.binssContext = binssContext;
    }

    public void provideReferenceValue(String refName, Object value) {
        providedValues.put(refName, value);
    }

    public <T> Optional<T> getReferenceValue(String refName, Class<T> valueClass) {
        return Optional.ofNullable(getReferenceValue(refName)).map(value -> binssContext.convertValue(value, valueClass));
    }

    public Object getReferenceValue(String refName) {
        return providedValues.get(refName);
    }

}
