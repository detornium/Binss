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

package com.detornium.binss.serializers;

import com.detornium.binss.*;
import com.detornium.binss.io.BinaryInputStream;
import com.detornium.binss.io.BinaryOutputStream;

import java.io.EOFException;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.*;
import java.util.function.Supplier;

public class CollectionSerializer<E, T extends Collection<E>> extends AbstractSequenceSerializer<T> {
    private final Supplier<T> collectionSupplier;

    private final Serializer<E> elementSerializer;

    @SuppressWarnings("unchecked")
    public CollectionSerializer(BinssContext context, AnnotatedClass<T> annotatedClass) {
        super(annotatedClass);

        var collectionClass = annotatedClass.getType();

        AnnotatedClass<E> elementAnnotatedClass = annotatedClass.getElementsClass(0);
        elementSerializer = context.getSerializerProvider().provide(elementAnnotatedClass);

        if (collectionClass.isInterface()) {
            if (Set.class.equals(collectionClass)) {
                this.collectionSupplier = () -> (T) new LinkedHashSet<E>();
            } else if (List.class.equals(collectionClass)) {
                this.collectionSupplier = () -> (T) new ArrayList<E>();
            } else {
                throw new SerializationException(String.format("Unsupported collection interface: %s", collectionClass));
            }
        } else if (EnumSet.class.equals(collectionClass)) {
            this.collectionSupplier = () -> (T) (Collection<?>) EnumSet.noneOf((Class<? extends Enum>) elementAnnotatedClass.getType());
        } else {
            this.collectionSupplier = () -> {
                try {
                    return collectionClass.getConstructor().newInstance();
                } catch (InstantiationException | IllegalAccessException | InvocationTargetException |
                         NoSuchMethodException e) {
                    throw new SerializationException(e);
                }
            };
        }
    }

    @Override
    protected T readSequence(DeserializationContext context, BinaryInputStream is, Integer length) throws IOException {
        int readLength = length == null ? Integer.MAX_VALUE : length;

        T result = null;
        long offset = 0;
        try {
            result = collectionSupplier.get();
            for (int idx = 0; idx < readLength; idx++) {
                offset = is.getCurrentOffset();
                result.add(elementSerializer.read(context, is));
            }
        } catch (EOFException eofException) {
            if (length != null || offset != is.getCurrentOffset()) {
                throw new SerializationException("Unexpected end of stream", eofException);
            }
        }

        return result;
    }

    @Override
    protected int writeSequence(SerializationContext context, BinaryOutputStream os, T obj) throws IOException {
        for (E element : obj) {
            elementSerializer.write(context, os, element);
        }

        return obj.size();
    }
}
