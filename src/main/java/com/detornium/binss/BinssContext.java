package com.detornium.binss;

import com.detornium.binss.providers.SerializerProvider;
import com.detornium.binss.providers.ValueConverterProvider;

public interface BinssContext {
    SerializerProvider getSerializerProvider();

    ValueConverterProvider getValueConverterProvider();
}
