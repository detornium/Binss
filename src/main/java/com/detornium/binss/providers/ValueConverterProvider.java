package com.detornium.binss.providers;

import com.detornium.binss.SerializationException;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class ValueConverterProvider {
    private static final ValueConverter<Object, Object> IDENTITY_CONVERTER = v -> v;

    private final Map<Class<?>, Map<Class<?>, ValueConverter<Object, Object>>> converters = new HashMap<>();

    @SuppressWarnings("unchecked")
    public <T, R> void registerConverter(Class<T> from, Class<R> to, ValueConverter<T, R> converter) {
        converters.computeIfAbsent(from, k -> new HashMap<>()).put(to, (ValueConverter<Object, Object>) converter);
    }

    @SuppressWarnings("unchecked")
    public <T, R> Optional<ValueConverter<T, R>> provideValueConverter(Class<T> from, Class<R> to) {
        return to.isAssignableFrom(from)  //
                ? Optional.of((ValueConverter<T, R>) IDENTITY_CONVERTER) //
                : Optional.ofNullable(converters.get(from)).map(toConverters -> (ValueConverter<T, R>) toConverters.get(to)); //
    }

    @SuppressWarnings("unchecked")
    public <T> T convertValue(Object value, Class<T> valueClass) {
        if (value != null) {
            Optional<ValueConverter<Object, T>> optionalConverter = provideValueConverter((Class<Object>) value.getClass(), valueClass);
            return optionalConverter.orElseThrow(() -> new SerializationException(String.format("Value from class %s to class %s not found", value.getClass().getName(), valueClass.getName()))).convert(value);
        }

        return null;
    }
}
