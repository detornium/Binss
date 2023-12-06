package com.detornium.binss.serializers;

import com.detornium.binss.*;
import com.detornium.binss.annotations.NumberType;
import com.detornium.binss.io.BinaryInputStream;
import com.detornium.binss.io.BinaryOutputStream;
import com.detornium.binss.providers.ValueConverter;
import com.detornium.binss.providers.ValueConverterProvider;

import java.io.IOException;
import java.util.function.Supplier;

public class NumberSerializer<T> extends Serializer<T> {

    private ReadFunction<T> readFunction;
    private WriteFunction<T> writeFunction;
    private Supplier<T> nullValueMapper;

    public NumberSerializer(BinssContext context, AnnotatedClass<T> annotatedClass) {
        super(annotatedClass.getType());

        Class<T> clazz = annotatedClass.getType();

        var numberType = annotatedClass.getAnnotationByClass(NumberType.class)
                .orElseThrow(() -> new SerializationException("No NumberType annotation found"));

        var valueConverterProvider = context.getValueConverterProvider();

        switch (numberType.value()) {
            case UNSIGNED_BYTE -> {
                this.readFunction = prepareReadFunction((c, is) -> is.readUnsignedByte(), Integer.class, clazz, valueConverterProvider);
                this.writeFunction = prepareWriteFunction((c, os, v) -> os.writeUnsignedByte(v), clazz, Integer.class, valueConverterProvider);
                this.nullValueMapper = () -> (T) Integer.valueOf(0);
            }
            case SIGNED_BYTE -> {
                this.readFunction = prepareReadFunction((c, is) -> is.readByte(), Byte.class, clazz, valueConverterProvider);
                this.writeFunction = prepareWriteFunction((c, os, v) -> os.writeByte(v), clazz, Byte.class, valueConverterProvider);
                this.nullValueMapper = () -> (T) Byte.valueOf((byte) 0);
            }
            case UNSIGNED_SHORT -> {
                this.readFunction = prepareReadFunction((c, is) -> is.readUnsignedShort(), Integer.class, clazz, valueConverterProvider);
                this.writeFunction = prepareWriteFunction((c, os, v) -> os.writeUnsignedShort(v), clazz, Integer.class, valueConverterProvider);
                this.nullValueMapper = () -> (T) Integer.valueOf(0);
            }
            case SIGNED_SHORT -> {
                this.readFunction = prepareReadFunction((c, is) -> is.readShort(), Short.class, clazz, valueConverterProvider);
                this.writeFunction = prepareWriteFunction((c, os, v) -> os.writeShort(v), clazz, Short.class, valueConverterProvider);
                this.nullValueMapper = () -> (T) Short.valueOf((short) 0);
            }
            case UNSIGNED_INT -> {
                this.readFunction = prepareReadFunction((c, is) -> is.readUnsignedInt(), Long.class, clazz, valueConverterProvider);
                this.writeFunction = prepareWriteFunction((c, os, v) -> os.writeUnsignedInt(v), clazz, Long.class, valueConverterProvider);
                this.nullValueMapper = () -> (T) Long.valueOf(0);
            }
            case SIGNED_INT -> {
                this.readFunction = prepareReadFunction((c, is) -> is.readInt(), Integer.class, clazz, valueConverterProvider);
                this.writeFunction = prepareWriteFunction((c, os, v) -> os.writeInt(v), clazz, Integer.class, valueConverterProvider);
                this.nullValueMapper = () -> (T) Integer.valueOf(0);
            }
            case SIGNED_LONG -> {
                this.readFunction = prepareReadFunction((c, is) -> is.readLong(), Long.class, clazz, valueConverterProvider);
                this.writeFunction = prepareWriteFunction((c, os, v) -> os.writeLong(v), clazz, Long.class, valueConverterProvider);
                this.nullValueMapper = () -> (T) Long.valueOf(0);
            }
            case FLOAT -> {
                this.readFunction = prepareReadFunction((c, is) -> is.readFloat(), Float.class, clazz, valueConverterProvider);
                this.writeFunction = prepareWriteFunction((c, os, v) -> os.writeFloat(v), clazz, Float.class, valueConverterProvider);
                this.nullValueMapper = () -> (T) Float.valueOf(0);
            }
            case DOUBLE -> {
                this.readFunction = prepareReadFunction((c, is) -> is.readDouble(), Double.class, clazz, valueConverterProvider);
                this.writeFunction = prepareWriteFunction((c, os, v) -> os.writeDouble(v), clazz, Double.class, valueConverterProvider);
                this.nullValueMapper = () -> (T) Double.valueOf(0);
            }
            case STRING -> {
                int length = numberType.length();
                this.readFunction = prepareReadFunction((c, is) -> is.readNullTerminatedString(length), String.class, clazz, valueConverterProvider);
                this.writeFunction = prepareWriteFunction((c, os, str) -> os.writeNullTerminatedString(str, length), clazz, String.class, valueConverterProvider);
                this.nullValueMapper = () -> (T) "0";
            }
        }
    }

    private <S> ReadFunction<T> prepareReadFunction(ReadFunction<S> readFunction, Class<S> srcClass, Class<T> resClass, ValueConverterProvider valueConverterProvider) {
        var converter = resClass != srcClass ? provideValueConverter(srcClass, resClass, valueConverterProvider) : null;
        return converter == null ? (c, is) -> (T) readFunction.read(c, is) : (c, is) -> converter.convert(readFunction.read(c, is));
    }

    private <S> WriteFunction<T> prepareWriteFunction(WriteFunction<S> writeFunction, Class<T> srcClass, Class<S> resClass, ValueConverterProvider valueConverterProvider) {
        var converter = resClass != srcClass ? provideValueConverter(srcClass, resClass, valueConverterProvider) : null;
        return converter == null ? (c, os, obj) -> writeFunction.write(c, os, (S) obj) : (c, os, obj) -> writeFunction.write(c, os, converter.convert(obj));
    }

    private <S, R> ValueConverter<S, R> provideValueConverter(Class<S> srcClass, Class<R> resClass, ValueConverterProvider valueConverterProvider) {
        return valueConverterProvider.provideValueConverter(srcClass, resClass).orElseThrow(() -> new IllegalArgumentException("No converter found for " + srcClass + " -> " + resClass));
    }

    @Override
    public T read(DeserializationContext context, BinaryInputStream is) throws IOException, SerializationException {
        return readFunction.read(context, is);
    }

    @Override
    public void write(SerializationContext context, BinaryOutputStream os, T obj) throws IOException, SerializationException {
        if (obj == null) {
            obj = nullValueMapper.get();
        }

        writeFunction.write(context, os, obj);
    }

}
