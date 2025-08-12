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
import com.detornium.binss.annotations.NumberType;
import com.detornium.binss.io.BinaryInputStream;
import com.detornium.binss.io.BinaryOutputStream;
import com.detornium.binss.providers.ValueConverter;
import com.detornium.binss.providers.ValueConverterProvider;
import com.detornium.binss.serializers.functions.SimpleBatchReadFunction;
import com.detornium.binss.serializers.functions.SimpleBatchWriteFunction;
import com.detornium.binss.serializers.functions.SimpleReadFunction;
import com.detornium.binss.serializers.functions.SimpleWriteFunction;

import java.io.IOException;
import java.util.function.Supplier;

public class NumberSerializer<T> extends AbstractSerializer<T> implements BatchSerializer<Object, T> {

    private SimpleReadFunction<T> readFunction;
    private SimpleWriteFunction<T> writeFunction;

    private SimpleBatchReadFunction<Object> batchReadFunction;
    private SimpleBatchWriteFunction<Object> batchWriteFunction;

    private Supplier<T> nullValueMapper;

    public NumberSerializer(BinssContext context, AnnotatedClass<T> annotatedClass) {
        super(annotatedClass.getType());

        Class<T> clazz = annotatedClass.getType();

        var numberType = annotatedClass.getAnnotationByClass(NumberType.class)
                .orElseThrow(() -> new SerializationException("No NumberType annotation found"));

        var valueConverterProvider = context.getValueConverterProvider();

        switch (numberType.value()) {
            case UNSIGNED_BYTE -> {
                prepareReadWriteFunctions(BinaryInputStream::readUnsignedByte, BinaryOutputStream::writeUnsignedByte, Integer.class, clazz, valueConverterProvider);
                prepareBatchReadWriteFunctions(BinaryInputStream::readBoxedUnsignedBytes, BinaryOutputStream::writeUnsignedBytesBoxed,
                        BinaryInputStream::readUnsignedBytes, BinaryOutputStream::writeUnsignedBytes,
                        Integer.class, int.class, clazz, valueConverterProvider);
                this.nullValueMapper = () -> (T) Integer.valueOf(0);
            }
            case SIGNED_BYTE -> {
                prepareReadWriteFunctions(BinaryInputStream::readByte, BinaryOutputStream::writeByte, Byte.class, clazz, valueConverterProvider);
                prepareBatchReadWriteFunctions(BinaryInputStream::readBoxedBytes, BinaryOutputStream::writeBytesBoxed,
                        BinaryInputStream::readBytes, BinaryOutputStream::writeBytes,
                        Byte.class, byte.class, clazz, valueConverterProvider);
                this.nullValueMapper = () -> (T) Byte.valueOf((byte) 0);
            }
            case UNSIGNED_SHORT -> {
                prepareReadWriteFunctions(BinaryInputStream::readUnsignedShort, BinaryOutputStream::writeUnsignedShort, Integer.class, clazz, valueConverterProvider);
                prepareBatchReadWriteFunctions(BinaryInputStream::readBoxedUnsignedShorts, BinaryOutputStream::writeUnsignedShortsBoxed,
                        BinaryInputStream::readUnsignedShorts, BinaryOutputStream::writeUnsignedShorts,
                        Integer.class, int.class, clazz, valueConverterProvider);
                this.nullValueMapper = () -> (T) Integer.valueOf(0);
            }
            case SIGNED_SHORT -> {
                prepareReadWriteFunctions(BinaryInputStream::readShort, BinaryOutputStream::writeShort, Short.class, clazz, valueConverterProvider);
                prepareBatchReadWriteFunctions(BinaryInputStream::readBoxedShorts, BinaryOutputStream::writeShortsBoxed,
                        BinaryInputStream::readShorts, BinaryOutputStream::writeShorts,
                        Short.class, short.class, clazz, valueConverterProvider);
                this.nullValueMapper = () -> (T) Short.valueOf((short) 0);
            }
            case UNSIGNED_INT -> {
                prepareReadWriteFunctions(BinaryInputStream::readUnsignedInt, BinaryOutputStream::writeUnsignedInt, Long.class, clazz, valueConverterProvider);
                prepareBatchReadWriteFunctions(BinaryInputStream::readBoxedUnsignedInts, BinaryOutputStream::writeUnsignedIntsBoxed,
                        BinaryInputStream::readUnsignedInts, BinaryOutputStream::writeUnsignedInts,
                        Long.class, long.class, clazz, valueConverterProvider);
                this.nullValueMapper = () -> (T) Long.valueOf(0);
            }
            case SIGNED_INT -> {
                prepareReadWriteFunctions(BinaryInputStream::readInt, BinaryOutputStream::writeInt, Integer.class, clazz, valueConverterProvider);
                prepareBatchReadWriteFunctions(BinaryInputStream::readBoxedInts, BinaryOutputStream::writeIntsBoxed,
                        BinaryInputStream::readInts, BinaryOutputStream::writeInts,
                        Integer.class, int.class, clazz, valueConverterProvider);
                this.nullValueMapper = () -> (T) Integer.valueOf(0);
            }
            case SIGNED_LONG -> {
                prepareReadWriteFunctions(BinaryInputStream::readLong, BinaryOutputStream::writeLong, Long.class, clazz, valueConverterProvider);
                prepareBatchReadWriteFunctions(BinaryInputStream::readBoxedLongs, BinaryOutputStream::writeLongsBoxed,
                        BinaryInputStream::readLongs, BinaryOutputStream::writeLongs,
                        Long.class, long.class, clazz, valueConverterProvider);
                this.nullValueMapper = () -> (T) Long.valueOf(0);
            }
            case FLOAT -> {
                prepareReadWriteFunctions(BinaryInputStream::readFloat, BinaryOutputStream::writeFloat, Float.class, clazz, valueConverterProvider);
                prepareBatchReadWriteFunctions(BinaryInputStream::readBoxedFloats, BinaryOutputStream::writeFloatsBoxed,
                        BinaryInputStream::readFloats, BinaryOutputStream::writeFloats,
                        Float.class, float.class, clazz, valueConverterProvider);
                this.nullValueMapper = () -> (T) Float.valueOf(0);
            }
            case DOUBLE -> {
                prepareReadWriteFunctions(BinaryInputStream::readDouble, BinaryOutputStream::writeDouble, Double.class, clazz, valueConverterProvider);
                prepareBatchReadWriteFunctions(BinaryInputStream::readBoxedDoubles, BinaryOutputStream::writeDoublesBoxed,
                        BinaryInputStream::readDoubles, BinaryOutputStream::writeDoubles,
                        Double.class, double.class, clazz, valueConverterProvider);
                this.nullValueMapper = () -> (T) Double.valueOf(0);
            }
            case STRING -> {
                int length = numberType.length();
                prepareReadWriteFunctions(is -> is.readNullTerminatedString(length), (os, str) -> os.writeNullTerminatedString(str, length), String.class, clazz, valueConverterProvider);
                prepareBatchReadWriteFunctions((is, count) -> is.readNullTerminatedStrings(length, count), (os, v) -> os.writeNullTerminatedStrings(v, length),
                        null, null,
                        String.class, null, clazz, valueConverterProvider);
                this.nullValueMapper = () -> (T) "0";
            }
        }
    }

    private <S> void prepareReadWriteFunctions(SimpleReadFunction<S> readFunction, SimpleWriteFunction<S> writeFunction,
                                               Class<S> storageClass, Class<T> componentClass,
                                               ValueConverterProvider valueConverterProvider) {
        if (storageClass == componentClass) {
            this.readFunction = (SimpleReadFunction<T>) readFunction;
            this.writeFunction = (SimpleWriteFunction<T>) writeFunction;
        } else {
            var storageToComponentConverter = provideValueConverter(storageClass, componentClass, valueConverterProvider);
            var componentToStorageConverter = provideValueConverter(componentClass, storageClass, valueConverterProvider);

            this.readFunction = is -> storageToComponentConverter.convert(readFunction.read(is));
            this.writeFunction = (os, obj) -> writeFunction.write(os, componentToStorageConverter.convert(obj));
        }
    }

    private <BT, BTP> void prepareBatchReadWriteFunctions(SimpleBatchReadFunction<BT> readFunction, SimpleBatchWriteFunction<BT> writeFunction,
                                                          SimpleBatchReadFunction<BTP> primitiveReadFunction, SimpleBatchWriteFunction<BTP> primitiveWriteFunction,
                                                          Class<? extends Object> storageClass, Class<? extends Object> primitiveStorageClass,
                                                          Class<T> componentClass,
                                                          ValueConverterProvider valueConverterProvider) {
        if (storageClass == componentClass) {
            this.batchReadFunction = (SimpleBatchReadFunction<Object>) readFunction;
            this.batchWriteFunction = (SimpleBatchWriteFunction<Object>) writeFunction;
        } else if (primitiveStorageClass == componentClass) {
            this.batchReadFunction = (SimpleBatchReadFunction<Object>) primitiveReadFunction;
            this.batchWriteFunction = (SimpleBatchWriteFunction<Object>) primitiveWriteFunction;
        } else {
            Class<Object> componentArrayType = (Class<Object>) componentClass.arrayType();
            if (componentClass.isPrimitive() && primitiveStorageClass != null) {
                Class<Object> storageArrayType = (Class<Object>) primitiveStorageClass.arrayType();

                var storageToComponentConverter = provideValueConverter(storageArrayType, componentArrayType, valueConverterProvider);
                var componentToStorageConverter = provideValueConverter(componentArrayType, storageArrayType, valueConverterProvider);

                this.batchReadFunction = (is, count) -> storageToComponentConverter.convert(primitiveReadFunction.read(is, count));
                this.batchWriteFunction = (os, obj) -> primitiveWriteFunction.write(os, (BTP) componentToStorageConverter.convert(obj));
            } else {
                Class<Object> storageArrayType = (Class<Object>) storageClass.arrayType();

                var storageToComponentConverter = provideValueConverter(storageArrayType, componentArrayType, valueConverterProvider);
                var componentToStorageConverter = provideValueConverter(componentArrayType, storageArrayType, valueConverterProvider);

                this.batchReadFunction = (is, count) -> storageToComponentConverter.convert(readFunction.read(is, count));
                this.batchWriteFunction = (os, obj) -> writeFunction.write(os, (BT) componentToStorageConverter.convert(obj));
            }
        }
    }

    private <S, R> ValueConverter<S, R> provideValueConverter(Class<S> srcClass, Class<R> resClass, ValueConverterProvider valueConverterProvider) {
        return valueConverterProvider.provideValueConverter(srcClass, resClass).orElseThrow(() -> new IllegalArgumentException("No converter found for " + srcClass + " -> " + resClass));
    }

    @Override
    public T read(DeserializationContext context, BinaryInputStream is) throws IOException, SerializationException {
        return readFunction.read(is);
    }

    @Override
    public Object batchRead(DeserializationContext context, BinaryInputStream is, int count) throws IOException {
        return batchReadFunction.read(is, count);
    }

    @Override
    public void write(SerializationContext context, BinaryOutputStream os, T obj) throws IOException, SerializationException {
        if (obj == null) {
            obj = nullValueMapper.get();
        }

        writeFunction.write(os, obj);
    }

    @Override
    public void batchWrite(SerializationContext context, BinaryOutputStream os, Object obj) throws IOException {
        if (obj != null) {
            batchWriteFunction.write(os, obj);
        }
    }
}
