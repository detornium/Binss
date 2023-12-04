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
                this.readFunction = prepareReadFunction(BinaryInputStream::readUnsignedByte, Integer.class, clazz, valueConverterProvider);
                this.writeFunction = prepareWriteFunction(BinaryOutputStream::writeUnsignedByte, clazz, Integer.class, valueConverterProvider);
                this.nullValueMapper = () -> (T) Integer.valueOf(0);
            }
            case SIGNED_BYTE -> {
                this.readFunction = prepareReadFunction(BinaryInputStream::readByte, Byte.class, clazz, valueConverterProvider);
                this.writeFunction = prepareWriteFunction(BinaryOutputStream::writeByte, clazz, Byte.class, valueConverterProvider);
                this.nullValueMapper = () -> (T) Byte.valueOf((byte) 0);
            }
            case UNSIGNED_SHORT -> {
                this.readFunction = prepareReadFunction(BinaryInputStream::readUnsignedShort, Integer.class, clazz, valueConverterProvider);
                this.writeFunction = prepareWriteFunction(BinaryOutputStream::writeUnsignedShort, clazz, Integer.class, valueConverterProvider);
                this.nullValueMapper = () -> (T) Integer.valueOf(0);
            }
            case SIGNED_SHORT -> {
                this.readFunction = prepareReadFunction(BinaryInputStream::readShort, Short.class, clazz, valueConverterProvider);
                this.writeFunction = prepareWriteFunction(BinaryOutputStream::writeShort, clazz, Short.class, valueConverterProvider);
                this.nullValueMapper = () -> (T) Short.valueOf((short) 0);
            }
            case UNSIGNED_INT -> {
                this.readFunction = prepareReadFunction(BinaryInputStream::readUnsignedInt, Long.class, clazz, valueConverterProvider);
                this.writeFunction = prepareWriteFunction(BinaryOutputStream::writeUnsignedInt, clazz, Long.class, valueConverterProvider);
                this.nullValueMapper = () -> (T) Long.valueOf(0);
            }
            case SIGNED_INT -> {
                this.readFunction = prepareReadFunction(BinaryInputStream::readInt, Integer.class, clazz, valueConverterProvider);
                this.writeFunction = prepareWriteFunction(BinaryOutputStream::writeInt, clazz, Integer.class, valueConverterProvider);
                this.nullValueMapper = () -> (T) Integer.valueOf(0);
            }
            case SIGNED_LONG -> {
                this.readFunction = prepareReadFunction(BinaryInputStream::readLong, Long.class, clazz, valueConverterProvider);
                this.writeFunction = prepareWriteFunction(BinaryOutputStream::writeLong, clazz, Long.class, valueConverterProvider);
                this.nullValueMapper = () -> (T) Long.valueOf(0);
            }
            case FLOAT -> {
                this.readFunction = prepareReadFunction(BinaryInputStream::readFloat, Float.class, clazz, valueConverterProvider);
                this.writeFunction = prepareWriteFunction(BinaryOutputStream::writeFloat, clazz, Float.class, valueConverterProvider);
                this.nullValueMapper = () -> (T) Float.valueOf(0);
            }
            case DOUBLE -> {
                this.readFunction = prepareReadFunction(BinaryInputStream::readDouble, Double.class, clazz, valueConverterProvider);
                this.writeFunction = prepareWriteFunction(BinaryOutputStream::writeDouble, clazz, Double.class, valueConverterProvider);
                this.nullValueMapper = () -> (T) Double.valueOf(0);
            }
            case STRING -> {
                int length = numberType.length();
                this.readFunction = prepareReadFunction(is -> is.readNullTerminatedString(length), String.class, clazz, valueConverterProvider);
                this.writeFunction = prepareWriteFunction((os, str) -> os.writeNullTerminatedString(str, length), clazz, String.class, valueConverterProvider);
                this.nullValueMapper = () -> (T) "0";
            }
        }
    }

    private <S> ReadFunction<T> prepareReadFunction(ReadFunction<S> readFunction, Class<S> srcClass, Class<T> resClass, ValueConverterProvider valueConverterProvider) {
        var converter = resClass != srcClass ? provideValueConverter(srcClass, resClass, valueConverterProvider) : null;
        return converter == null ? is -> (T) readFunction.read(is) : is -> converter.convert(readFunction.read(is));
    }

    private <S> WriteFunction<T> prepareWriteFunction(WriteFunction<S> writeFunction, Class<T> srcClass, Class<S> resClass, ValueConverterProvider valueConverterProvider) {
        var converter = resClass != srcClass ? provideValueConverter(srcClass, resClass, valueConverterProvider) : null;
        return converter == null ? (os, obj) -> writeFunction.write(os, (S) obj) : (os, obj) -> writeFunction.write(os, converter.convert(obj));
    }

    private <S, R> ValueConverter<S, R> provideValueConverter(Class<S> srcClass, Class<R> resClass, ValueConverterProvider valueConverterProvider) {
        return valueConverterProvider.provideValueConverter(srcClass, resClass).orElseThrow(() -> new IllegalArgumentException("No converter found for " + srcClass + " -> " + resClass));
    }

    @Override
    public T read(DeserializationContext context, BinaryInputStream is) throws IOException, SerializationException {
        return readFunction.read(is);
    }

    @Override
    public void write(SerializationContext context, BinaryOutputStream os, T obj) throws IOException, SerializationException {
        if (obj == null) {
            obj = nullValueMapper.get();
        }

        writeFunction.write(os, obj);
    }

}
