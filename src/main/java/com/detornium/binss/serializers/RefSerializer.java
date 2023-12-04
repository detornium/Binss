package com.detornium.binss.serializers;

import com.detornium.binss.*;
import com.detornium.binss.annotations.RefPlaceholder;
import com.detornium.binss.io.BinaryInputStream;
import com.detornium.binss.io.BinaryOutputStream;

import java.io.IOException;
import java.io.OutputStream;

public class RefSerializer<T> extends AbstractDelegateSerializer<T> {
    private final RefPlaceholder refPlaceholder;

    public RefSerializer(BinssContext context, AnnotatedClass<T> annotatedClass) {
        super(context, annotatedClass, RefPlaceholder.class);

        refPlaceholder = annotatedClass.getAnnotationByClass(RefPlaceholder.class)
                .orElseThrow(() -> new SerializationException("RefPlaceholder annotation not found"));
    }

    @Override
    public T read(DeserializationContext context, BinaryInputStream is) throws IOException {
        T value = super.read(context, is);
        context.provideReferenceValue(refPlaceholder.value(), value);
        return value;
    }

    @Override
    public void write(SerializationContext context, BinaryOutputStream os, T obj) throws IOException {
        if (refPlaceholder.type() == RefPlaceholder.Type.REFERENCE) {
            // estimate value size
            long size;
            try (BinaryOutputStream estimationOs = new BinaryOutputStream(OutputStream.nullOutputStream())) {
                super.write(context, estimationOs, obj);
                size = estimationOs.getCurrentOffset();
            }

            BinaryOutputStream deferredWriteOutputStream = os.writeDeferred(size);
            context.addValueProvisionListener(refPlaceholder.value(), getObjectClass(), value -> {
                try (deferredWriteOutputStream) {
                    super.write(context, deferredWriteOutputStream, value);
                } catch (IllegalArgumentException | IOException e) {
                    throw new SerializationException("Error during data deserialization", e);
                }
            });
        } else {
            context.provideReferenceValue(refPlaceholder.value(), obj);
            super.write(context, os, obj);
        }
    }
}
