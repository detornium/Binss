package com.detornium.binss;

import java.util.Optional;

public interface BinssContext {

    SerializerProvider getSerializerProvider();

    ValueConverterProvider getValueConverterProvider();

    default <T> T convertValue(Object value, Class<T> valueClass) {
        if (value != null) {
            Optional<ValueConverter<Object, T>> optionalConverter = getValueConverterProvider().provideValueConverter((Class<Object>) value.getClass(), valueClass);
            return optionalConverter.orElseThrow(() -> new SerializationException(String.format("Value from class %s to class %s not found", value.getClass().getName(), valueClass.getName()))).convert(value);
        }

        return null;
    }
}
