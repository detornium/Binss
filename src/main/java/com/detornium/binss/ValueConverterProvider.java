package com.detornium.binss;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class ValueConverterProvider {
    private static final ValueConverter<Object, Object> IDENTITY_CONVERTER = v -> v;

    private Map<Class<?>, Map<Class<?>, ValueConverter<Object, Object>>> converters = new HashMap<>();

    @SuppressWarnings("unchecked")
    public <T, R> void registerConverter(Class<T> from, Class<R> to, ValueConverter<T, R> converter) {
        converters.computeIfAbsent(from, k -> new HashMap<>()).put(to, (ValueConverter<Object, Object>) converter);
    }

    @SuppressWarnings("unchecked")
    public <T, R> Optional<ValueConverter<T, R>> provideValueConverter(Class<T> from, Class<R> to) {
        return from.equals(to)  //
                ? Optional.of((ValueConverter<T, R>) IDENTITY_CONVERTER) //
                : Optional.ofNullable(converters.get(from)).map(toConverters -> (ValueConverter<T, R>) toConverters.get(to)); //

    }
}
