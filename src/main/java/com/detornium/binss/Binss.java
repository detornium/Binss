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

import com.detornium.binss.io.BinaryInputStream;
import com.detornium.binss.io.BinaryOutputStream;
import com.detornium.binss.providers.SerializerProvider;
import com.detornium.binss.providers.ValueConverter;
import com.detornium.binss.providers.ValueConverterProvider;
import com.detornium.binss.providers.ValuesProvider;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class Binss<T> {
    private final Serializer<T> rootSerializer;

    private final BinssContext context;
    private final SerializerProvider serializerProvider;
    private final ValueConverterProvider valueConverterProvider;

    public Binss(Class<T> clazz) {

        this.context = new BinssContext() {
            @Override
            public SerializerProvider getSerializerProvider() {
                return serializerProvider;
            }

            @Override
            public ValueConverterProvider getValueConverterProvider() {
                return valueConverterProvider;
            }
        };

        this.serializerProvider = new SerializerProvider(context);
        this.valueConverterProvider = new ValueConverterProvider();
        this.rootSerializer = serializerProvider.provide(new AnnotatedClass<>(clazz));
    }

    public <CT, CR> void registerConverter(Class<CT> from, Class<CR> to, ValueConverter<CT, CR> converter) {
        valueConverterProvider.registerConverter(from, to, converter);
    }


    public void serialize(OutputStream os, T obj) throws IOException {
        SerializationContext context = new SerializationContext(new ValuesProvider(valueConverterProvider));
        rootSerializer.write(context, new BinaryOutputStream(os), obj);
    }

    public T deserialize(InputStream is) throws IOException {
        DeserializationContext context = new DeserializationContext(new ValuesProvider(valueConverterProvider));
        return rootSerializer.read(context, new BinaryInputStream(is));
    }
}
