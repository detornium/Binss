package com.detornium.binss;

import java.io.IOException;
import java.util.*;

public class SerializationContext {
    private BinssContext binssContext;
    private Map<String, Object> providedValues = new HashMap<>();

    private Map<String, List<ProvisionListenerData<Object>>> provisionListeners = new HashMap<>();

    public SerializationContext(BinssContext binssContext) {
        this.binssContext = binssContext;
    }

    public void provideReferenceValue(String refName, Object value) throws IOException {
        providedValues.put(refName, value);
        for (ProvisionListenerData<Object> provisionListenerData : provisionListeners.getOrDefault(refName, Collections.emptyList())) {
            provisionListenerData.getListener().accept(binssContext.convertValue(value, provisionListenerData.getValueClass()));
        }
        provisionListeners.remove(refName);
    }

    public <T> void addValueProvisionListener(String refName, Class<T> valueClass, ProvisionListener<T> listener) {
        provisionListeners.computeIfAbsent(refName, k -> new ArrayList<>()).add((ProvisionListenerData<Object>) new ProvisionListenerData<>(valueClass, listener));
    }

    public Object getReferenceValue(String refName) {
        return providedValues.get(refName);
    }

    public interface ProvisionListener<T> {
        void accept(T obj) throws IOException;
    }

    private static class ProvisionListenerData<T> {
        private final Class<T> valueClass;
        private final ProvisionListener<T> listener;

        public ProvisionListenerData(Class<T> valueClass, ProvisionListener<T> listener) {
            this.valueClass = valueClass;
            this.listener = listener;
        }

        public Class<T> getValueClass() {
            return valueClass;
        }

        public ProvisionListener<T> getListener() {
            return listener;
        }
    }
}
